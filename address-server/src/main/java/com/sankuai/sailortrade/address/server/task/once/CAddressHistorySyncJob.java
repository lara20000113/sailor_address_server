package com.sankuai.sailortrade.address.server.task.once;

import com.alibaba.fastjson.JSONObject;
import com.cip.crane.client.spring.annotation.Crane;
import com.dianping.cat.Cat;
import com.dianping.cat.message.Message;
import com.google.common.util.concurrent.RateLimiter;
import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftClientProxy;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.daojia.order.trade.datacenter.client.dto.common.OrderInfoDTO;
import com.sankuai.daojia.order.trade.datacenter.client.dto.enums.BizLineEnum;
import com.sankuai.daojia.order.trade.datacenter.client.dto.request.query.CommonQueryRequest;
import com.sankuai.daojia.order.trade.datacenter.client.dto.request.query.order.OrderBaseQueryReqDTO;
import com.sankuai.daojia.order.trade.datacenter.client.dto.response.CommonQueryResponse;
import com.sankuai.daojia.order.trade.datacenter.client.dto.response.ErrorRespDTO;
import com.sankuai.daojia.order.trade.datacenter.client.service.IOrderInfoQueryThriftService;
import com.sankuai.sailortrade.address.client.user.dto.CAddressHistoryDto;
import com.sankuai.sailortrade.address.client.user.dto.OrderRecipientInfoExt;
import com.sankuai.sailortrade.address.client.user.response.snapshot.CAddressHistorySyncResponse;
import com.sankuai.sailortrade.address.dao.domain.HistoryOrderAddressMapping;
import com.sankuai.sailortrade.address.dao.domain.HistoryOrderAddressMappingExample;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshotExample;
import com.sankuai.sailortrade.address.dao.mapper.HistoryOrderAddressMappingMapper;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressSnapshotMapper;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.mafka.producer.CAddressHistorySyncResultProducer;
import com.sankuai.sailortrade.address.server.task.once.param.CAddressHistorySyncParam;
import com.sankuai.sailortrade.address.server.task.once.param.SnapshotSync2TokenServiceParam;
import com.sankuai.sailortrade.address.server.utils.IdGeneratorHelper;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.thrift.TException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CAddressHistorySyncJob {

    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_order_trade_datacenter}",
            filterByServiceName = true, timeout = 2000)
    private IOrderInfoQueryThriftService orderInfoQueryThriftService;

    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;
    @Autowired
    private UserAddressSnapshotMapper userAddressSnapshotMapper;
    @Autowired
    private HistoryOrderAddressMappingMapper historyOrderAddressMappingMapper;
    @Autowired
    private IdGeneratorHelper idGeneratorHelper;
    @Autowired
    private CAddressHistorySyncResultProducer cAddressHistorySyncResultProducer;

    @ConfigValue(key = "c_history_address_to_snapshot_batch_max_count", defaultValue = "1000000")
    private Integer MAX_COUNT;

    @ConfigValue(key = "c_history_address_to_snapshot_rate_limit", defaultValue = "10")
    private Integer RATE_LIMIT;

    @ConfigValue(key = "c_history_address_to_snapshot_task_switch", defaultValue = "false")
    private Boolean taskSwitch;

    @Autowired
    private SnapshotSync2TokenService snapshotSync2TokenService;

    private RateLimiter processRateLimiter;

    @PostConstruct
    public void init() {
        processRateLimiter = RateLimiter.create(RATE_LIMIT);
    }

    public void syncCAddressHistoryToSnapshot(String param) {
        CAddressHistorySyncParam syncParam = Jsons.parse(param, CAddressHistorySyncParam.class);
        syncCAddressHistoryToSnapshot(syncParam);
    }

    @Crane("sync_c_address_history_to_snapshot")
    public void syncCAddressHistoryToSnapshot(CAddressHistorySyncParam param) {
        log.info("CAddressHistorySyncJob syncCAddressHistoryToSnapshot start, param={}", param);
        processRateLimiter.setRate(RATE_LIMIT);

        // 优先同步指定订单，指定订单时，会强制更新关联表并发送mafka消息
        if (param.getSyncBySpecificId()) {
            // TSP批量查询接口一次最多只能查询100条
            if (CollectionUtils.isEmpty(param.getOrderIdList()) || param.getOrderIdList().size() > 100) {
                log.info("CAddressHistorySyncJob syncCAddressHistoryToSnapshot " +
                        "empty orderIdList or exceed limit");
                return;
            }
            List<CAddressHistoryDto> addressList = getTspHistoryAddressByIds(param.getOrderIdList());
            log.info("CAddressHistorySyncJob  syncCAddressHistoryToSnapshot " +
                    "query and filter out address size: {}", addressList.size());
            processAddressList(addressList);

        } else {// 按照范围同步，不一定会强制更新关联表和发mafka消息，需要依据入参forceUpdate操作
            Long currentId = param.getStartId() != 0 ? param.getStartId() : historyOrderAddressMappingMapper.selectMaxOrderId();
            long count = 0;
            while (taskSwitch && count < MAX_COUNT) {
                log.info("CAddressHistorySyncJob  syncCAddressHistoryToSnapshot " +
                        "currentId: {}", currentId);
                Pair<List<CAddressHistoryDto>, Long> result = getTspHistoryAddressByRange(currentId, param.getForceUpdate());
                List<CAddressHistoryDto> addressList = result.getLeft();
                count += addressList.size();
                currentId = result.getRight();
                log.info("CAddressHistorySyncJob  syncCAddressHistoryToSnapshot " +
                        "query and filter out address size: {}", addressList.size());
                processAddressList(addressList);
            }
        }
    }

    private List<CAddressHistoryDto> getTspHistoryAddressByIds(List<Long> orderIds) {
        CommonQueryRequest<OrderBaseQueryReqDTO> request = createQueryRequestByIds(orderIds);
        log.info("CAddressHistorySyncJob getTspHistoryAddressByIds request: {}", Jsons.writeToString(request));
        CommonQueryResponse<List<OrderInfoDTO>, ErrorRespDTO> response =
                orderInfoQueryThriftService.queryByOrderIdListSlave(request);

        if (!response.isSuccess()) {
            Cat.logEvent("CAddressHistorySyncJob.TSP.QueryIds", "GetTspResultFailed",
                    Message.SUCCESS, "orderIds=" + Jsons.writeToString(orderIds));
            log.error("CAddressHistorySyncJob getTspHistoryAddressByIds failed to get tsp history address, " +
                    "error: {}", response.getErrorResp());
            return Collections.emptyList();
        }

        Cat.logEvent("CAddressHistorySyncJob.TSP.QueryIds", "GetTspResultSuccess");
        log.info("CAddressHistorySyncJob getTspHistoryAddressByIds response size: {}", response.getResponse().size());
        return filterResponse(response, Boolean.TRUE);
    }

    private Pair<List<CAddressHistoryDto>, Long> getTspHistoryAddressByRange(Long startId, Boolean forceUpdate) {
        CommonQueryRequest<OrderBaseQueryReqDTO> request = createQueryRequestByRange(startId);
        log.info("CAddressHistorySyncJob getTspHistoryAddressByRange request: {}", Jsons.writeToString(request));
        CommonQueryResponse<List<OrderInfoDTO>, ErrorRespDTO> response =
                orderInfoQueryThriftService.batchQueryByOrderIdScopeArchive(request);

        if (!response.isSuccess()) {
            Cat.logEvent("CAddressHistorySyncJob.TSP.QueryRange", "GetTspResultFailed",
                    Message.SUCCESS, "startId=" + startId);
            log.error("CAddressHistorySyncJob logError failed to get tsp history address, error: {}", response.getErrorResp());
            return Pair.of(Collections.emptyList(), startId + 1);
        }

        Cat.logEvent("CAddressHistorySyncJob.TSP.QueryRange", "GetTspResultSuccess");
        log.info("CAddressHistorySyncJob getTspHistoryAddressByRange response size: {}", response.getResponse().size());
        return Pair.of(filterResponse(response, forceUpdate), getNextId(response.getResponse(), startId));
    }

    private CommonQueryRequest<OrderBaseQueryReqDTO> createQueryRequestByIds(List<Long> orderIds) {
        CommonQueryRequest<OrderBaseQueryReqDTO> request = new CommonQueryRequest<>();
        OrderBaseQueryReqDTO reqDTO = new OrderBaseQueryReqDTO();
        reqDTO.setOrderIdList(orderIds);
        request.setRequest(reqDTO);
        return request;
    }

    private CommonQueryRequest<OrderBaseQueryReqDTO> createQueryRequestByRange(Long startId) {
        CommonQueryRequest<OrderBaseQueryReqDTO> request = new CommonQueryRequest<>();
        OrderBaseQueryReqDTO reqDTO = new OrderBaseQueryReqDTO();
        reqDTO.setOrderId(startId);
        request.setRequest(reqDTO);
        return request;
    }

    private List<CAddressHistoryDto> filterResponse(CommonQueryResponse<List<OrderInfoDTO>, ErrorRespDTO> response, Boolean forceUpdate) {
        return response.getResponse()
                .stream()
                .filter(Objects::nonNull)
                .filter(this::isDeliveryOrder)
                .map(dto -> mapToCAddressHistoryDto(dto, forceUpdate))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private boolean isDeliveryOrder(OrderInfoDTO orderInfoDTO) {
        try {
            return Objects.equals(orderInfoDTO.getUserGetMode(), "delivery")
                    && Objects.equals(orderInfoDTO.getBizLine().getCode(), BizLineEnum.WAIMAI.getCode());
        } catch (Exception e) {
            log.error("CAddressHistorySyncJob isDeliveryOrder error, dto: {}", Jsons.writeToString(orderInfoDTO));
            return false;
        }
    }

    private CAddressHistoryDto mapToCAddressHistoryDto(OrderInfoDTO orderInfoDTO, Boolean forceUpdate) {
        log.info("CAddressHistorySyncJob mapToCAddressHistoryDto orderInfoDTO: {}",
                Jsons.writeToString(orderInfoDTO));

        OrderRecipientInfoExt orderRecipientInfoExt = JSONObject.parseObject(
                orderInfoDTO.getRecipientInfoExt(), OrderRecipientInfoExt.class);
        Long orderId = orderInfoDTO.getOrderId();

        if (orderRecipientInfoExt == null) {
            Cat.logEvent("CAddressHistorySyncJob.OrderRecipientInfoExt", "IsNull",
                    Message.SUCCESS, "orderId=" + orderId);
            log.error("CAddressHistorySyncJob mapToCAddressHistoryDto OrderRecipientInfoExt is null, orderId: {}",
                    orderId);
            return null;
        }

        if (forceUpdate
                || Objects.isNull(orderRecipientInfoExt.getAscode())
                || Objects.equals(orderRecipientInfoExt.getAscode(), "0")) {
            CAddressHistoryDto cAddressHistoryDto = new CAddressHistoryDto();
            cAddressHistoryDto.setOrderId(orderId);
            cAddressHistoryDto.setUserId(orderInfoDTO.getUserId());
            BeanUtils.copyProperties(orderRecipientInfoExt, cAddressHistoryDto);

            String logEventSuffix = forceUpdate ? "NotNullAndForceUpdate" : "NotNullAndSync";
            Cat.logEvent("CAddressHistorySyncJob.OrderRecipientInfoExt", logEventSuffix,
                    Message.SUCCESS, "orderId=" + orderId);
            log.info("CAddressHistorySyncJob mapToCAddressHistoryDto {}, orderId: {}", logEventSuffix, orderId);

            return cAddressHistoryDto;
        } else {
            Cat.logEvent("CAddressHistorySyncJob.OrderRecipientInfoExt", "NotNullButNotSync",
                    Message.SUCCESS, "orderId=" + orderId);
            log.info("CAddressHistorySyncJob mapToCAddressHistoryDto NotNullButNotSync, orderId: {}", orderId);
            return null;
        }
    }

    private void processAddressList(List<CAddressHistoryDto> addressList) {
        addressList.forEach(this::processAddressDto);
    }

    private void processAddressDto(CAddressHistoryDto dto) {
        processRateLimiter.acquire();
        try {
            decryptAddress(dto);
            HistoryOrderAddressMapping historyOrderAddressMapping = handleSnapshot(dto);
            sendSyncResult(historyOrderAddressMapping);
            try {
                SnapshotSync2TokenServiceParam param = new SnapshotSync2TokenServiceParam();
                param.setSnapshotCodes(Collections.singletonList(historyOrderAddressMapping.getAddressSnapshotCode()));
                snapshotSync2TokenService.fixTokenServiceAddressData(param);
            } catch (GeneralSecurityException e) {
                log.error("syncCAddressHistoryToSnapshot failed to send data to token service", e);
            }
            log.info("CAddressHistorySyncJob processAddressDto success, dto={}", dto);
        } catch (Exception e) {
            log.error("CAddressHistorySyncJob processAddressDto Error processing address dto", e);
        }
    }

    private void decryptAddress(CAddressHistoryDto dto) throws GeneralSecurityException {
        log.info("CAddressHistorySyncJob decryptAddress dto before decrypt: {}", Jsons.writeToString(dto));
        dto.setPhonePlainText(
                Optional.ofNullable(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, dto.getPhoneEnc()))
                        .orElse("")
        );
        dto.setAddressDetailPlainText(
                Optional.ofNullable(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, dto.getDetailEncrypt()))
                        .orElse("")
        );
        dto.setAddressLocationPlainText(
                Optional.ofNullable(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, dto.getAddressLocation()))
                        .orElse("")
        );
        dto.setBuildingNumberPlainText(
                Optional.ofNullable(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, dto.getBuildingNumberEnc()))
                        .orElse("")
        );
        dto.setUnitNumberPlainText(
                Optional.ofNullable(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, dto.getUnitNumberEnc()))
                        .orElse("")
        );
        log.info("CAddressHistorySyncJob decryptAddress dto after decrypt: {}", Jsons.writeToString(dto));
    }

    private HistoryOrderAddressMapping handleSnapshot(CAddressHistoryDto dto) throws TException, GeneralSecurityException {
        log.info("CAddressHistorySyncJob handleSnapshot dto: {}", Jsons.writeToString(dto));
        List<UserAddressSnapshot> snapshots = querySnapshotList(dto);
        log.info("CAddressHistorySyncJob handleSnapshot querySnapshotList snapshots: {}", Jsons.writeToString(snapshots));

        UserAddressSnapshot snapshot;
        if (snapshots.isEmpty()) {
            Cat.logEvent("CAddressHistorySyncJob.handleSnapshot", "empty");
            snapshot = createNewSnapshot(dto);
        } else if (snapshots.size() == 1) {
            Cat.logEvent("CAddressHistorySyncJob.handleSnapshot", "exactlyOne");
            snapshot = snapshots.get(0);
        } else {
            Cat.logEvent("CAddressHistorySyncJob.handleSnapshot", "moreThanOne");
            snapshot = snapshots.stream().max(Comparator.comparing(UserAddressSnapshot::getUtime)).get();
            //log.error("CAddressHistorySyncJob handleSnapshot querySnapshotList moreThanOne, snapshots: {}", Jsons.writeToString(snapshots));
            //return null;
        }

        return updateHistoryOrderMapping(dto, snapshot);
    }

    private UserAddressSnapshot createNewSnapshot(CAddressHistoryDto dto) throws TException, GeneralSecurityException {
        UserAddressSnapshot newSnapshot = buildSnapshot(dto);
        userAddressSnapshotMapper.insertSelective(newSnapshot);
        return newSnapshot;
    }

    private HistoryOrderAddressMapping updateHistoryOrderMapping(CAddressHistoryDto dto, UserAddressSnapshot snapshot) {
        HistoryOrderAddressMappingExample example = new HistoryOrderAddressMappingExample();
        example.createCriteria()
                .andOrderIdEqualTo(dto.getOrderId())
                .andAddressSnapshotCodeEqualTo(snapshot.getAddressSnapshotCode());
        log.info("CAddressHistorySyncJob updateHistoryOrderMapping example: {}",
                Jsons.writeToString(example));
        List<HistoryOrderAddressMapping> historyOrderAddressMappings =
                historyOrderAddressMappingMapper.selectByExample(example);
        log.info("CAddressHistorySyncJob updateHistoryOrderMapping historyOrderAddressMappings: {}",
                Jsons.writeToString(historyOrderAddressMappings));

        HistoryOrderAddressMapping mapping = new HistoryOrderAddressMapping();
        if (historyOrderAddressMappings.isEmpty()) {
            Cat.logEvent("CAddressHistorySyncJob.updateHistoryOrderMapping", "empty");
            mapping.setOrderId(dto.getOrderId());
            mapping.setAddressSnapshotCode(snapshot.getAddressSnapshotCode());
            mapping.setCtime(Instant.now().toEpochMilli());
            mapping.setUtime(Instant.now().toEpochMilli());
            if (historyOrderAddressMappingMapper.insertSelective(mapping) != 1) {
                Cat.logEvent("CAddressHistorySyncJob.insertHistoryOrderMapping", "insertFailed");
                log.error("CAddressHistorySyncJob updateHistoryOrderMapping mapping insert failed");
                return null;
            }
            Cat.logEvent("CAddressHistorySyncJob.insertHistoryOrderMapping", "insertSuccess");
        } else if (historyOrderAddressMappings.size() == 1) {
            mapping = historyOrderAddressMappings.get(0);
            Cat.logEvent("CAddressHistorySyncJob.updateHistoryOrderMapping", "exactlyOne");
        } else {
            Cat.logEvent("CAddressHistorySyncJob.updateHistoryOrderMapping", "moreThanOne");
            log.error("CAddressHistorySyncJob updateHistoryOrderMapping too many records");
            return null;
        }

        log.info("CAddressHistorySyncJob updateHistoryOrderMapping mapping: {}",
                Jsons.writeToString(mapping));
        return mapping;
    }

    private void sendSyncResult(HistoryOrderAddressMapping mapping) {
        if (Objects.isNull(mapping)) {
            log.info("CAddressHistorySyncJob sendSyncResult snapshot is null");
            Cat.logEvent("sendSyncResult", "MappingIsNull");
            return;
        }
        Cat.logEvent("sendSyncResult", "MappingNotNull");

        CAddressHistorySyncResponse response = buildResponse(
                mapping.getOrderId(), mapping.getAddressSnapshotCode(),
                mapping.getCtime(), mapping.getUtime());
        cAddressHistorySyncResultProducer.sendMsg(response);
    }

    private Long getNextId(List<OrderInfoDTO> addressList, Long currentId) {
        return addressList.stream()
                .map(OrderInfoDTO::getOrderId)
                .max(Long::compareTo)
                .orElse(currentId) + 1;
    }


    private List<UserAddressSnapshot> querySnapshotList(CAddressHistoryDto dto) {
        UserAddressSnapshotExample example = new UserAddressSnapshotExample();
        UserAddressSnapshotExample.Criteria criteria = example.createCriteria();

        addCriteriaIfNotNull(dto.getUserId(), criteria::andUserIdEqualTo);
        addCriteriaIfNotNull(dto.getName(), criteria::andNameEqualTo);
        addCriteriaIfNotNull(dto.getInterCode(), criteria::andInterCodeEqualTo);
        addCriteriaIfNotNull(dto.getAddressName(), criteria::andAddressNameEqualTo);
        addCriteriaIfNotNull(dto.getHouseNumber(), criteria::andHouseNumberEqualTo);
        addCriteriaIfNotNull(dto.getLatitude(), criteria::andLatitudeEqualTo);
        addCriteriaIfNotNull(dto.getLongitude(), criteria::andLongitudeEqualTo);
        addCriteriaIfNotNull(dto.getStructType(), v -> criteria.andStructTypeEqualTo(v.byteValue()));

        criteria.andValidEqualTo(true);
        List<UserAddressSnapshot> snapshots = userAddressSnapshotMapper.selectByExample(example);
        return snapshots.stream()
                .filter(snapshot -> {
                    try {
                        String extra1 = dto.getExtra();
                        String extra2 = snapshot.getExtra();
                        Map<String, Object> extraMap1 = Jsons.readFromString(extra1);
                        Map<String, Object> extraMap2 = Jsons.readFromString(extra2);
                        for (String key : extraMap1.keySet()) {
                            Object value1 = extraMap1.get(key);
                            Object value2 = extraMap2.get(key);
                            if (!Objects.equals(value1, value2)) {
                                return false;
                            }
                        }
                        String phone = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, snapshot.getPhoneEncrypt());
                        String unitNumber = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, snapshot.getUnitNumberEncrypt());
                        String buildingNumber = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, snapshot.getBuildingNumberEncrypt());
                        String addressLocation = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, snapshot.getAddressLocationEncrypt());
                        String addressDetail = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, snapshot.getAddressDetail());
                        return Objects.equals(phone, dto.getPhonePlainText())
                                && Objects.equals(unitNumber, dto.getUnitNumberPlainText())
                                && Objects.equals(buildingNumber, dto.getBuildingNumberPlainText())
                                && Objects.equals(addressLocation, dto.getAddressLocationPlainText())
                                && Objects.equals(addressDetail, dto.getAddressDetailPlainText());
                    } catch (Exception e) {
                        return false;
                    }

                }).collect(Collectors.toList());
    }

    private <T> void addCriteriaIfNotNull(T value, Consumer<T> addCriteria) {
        if (value != null) {
            addCriteria.accept(value);
        }
    }

    private UserAddressSnapshot buildSnapshot(CAddressHistoryDto dto) throws TException, GeneralSecurityException {
        UserAddressSnapshot snapshot = new UserAddressSnapshot();
        snapshot.setAddressSnapshotCode(idGeneratorHelper.generateId());
        snapshot.setCtime(Instant.now().toEpochMilli());
        snapshot.setUtime(Instant.now().toEpochMilli());
        snapshot.setValid(true);

        setFieldIfNotNull(dto.getUserId(), snapshot::setUserId);
        setFieldIfNotNull(dto.getName(), snapshot::setName);
        setFieldIfNotNull(dto.getInterCode(), snapshot::setInterCode);
        setFieldIfNotNull(dto.getAddressName(), snapshot::setAddressName);
        setFieldIfNotNull(dto.getHouseNumber(), snapshot::setHouseNumber);
        setFieldIfNotNull(dto.getLatitude(), v -> snapshot.setLatitude(String.valueOf(v)));
        setFieldIfNotNull(dto.getLongitude(), v -> snapshot.setLongitude(String.valueOf(v)));
        setFieldIfNotNull(dto.getExtra(), snapshot::setExtra);
        setFieldIfNotNull(dto.getStructType(), v -> snapshot.setStructType(v.byteValue()));
        String phone = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, dto.getPhonePlainText());
        String unitNumber = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, dto.getUnitNumberPlainText());
        String buildingNumber = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, dto.getBuildingNumberPlainText());
        String addressLocation = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, dto.getAddressLocationPlainText());
        String addressDetail = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, dto.getAddressDetailPlainText());

        setFieldIfNotNull(addressDetail, snapshot::setAddressDetail);
        setFieldIfNotNull(addressLocation, snapshot::setAddressLocationEncrypt);
        setFieldIfNotNull(buildingNumber, snapshot::setBuildingNumberEncrypt);
        setFieldIfNotNull(unitNumber, snapshot::setUnitNumberEncrypt);
        setFieldIfNotNull(phone, snapshot::setPhoneEncrypt);

        return snapshot;
    }

    private <T> void setFieldIfNotNull(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }

    private CAddressHistorySyncResponse buildResponse(Long orderId, String snapshotCode, Long cTime, Long uTime) {
        CAddressHistorySyncResponse response = new CAddressHistorySyncResponse();
        response.setOrderId(orderId);
        response.setAddressSnapshotCode(snapshotCode);
        response.setCtime(cTime);
        response.setUtime(uTime);
        return response;
    }
}
