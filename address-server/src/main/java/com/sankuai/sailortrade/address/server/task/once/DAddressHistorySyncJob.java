package com.sankuai.sailortrade.address.server.task.once;

import com.dianping.cat.Cat;
import com.dianping.cat.message.Message;
import com.google.common.util.concurrent.RateLimiter;
import com.meituan.hotel.dlm.lock.Lock;
import com.meituan.hotel.dlm.service.IDistributedLockManager;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.sailortrade.address.client.user.dto.DAddressHistoryDto;
import com.sankuai.sailortrade.address.client.user.response.snapshot.DAddressHistorySyncResponse;
import com.sankuai.sailortrade.address.dao.domain.HistoryOrderAddressMapping;
import com.sankuai.sailortrade.address.dao.domain.HistoryOrderAddressMappingExample;
import com.sankuai.sailortrade.address.dao.mapper.HistoryOrderAddressMappingMapper;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mafka.producer.DAddressHistorySyncResultProducer;
import com.sankuai.sailortrade.address.server.task.once.param.SnapshotSync2TokenServiceParam;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DAddressHistorySyncJob {
    @Autowired
    private final HistoryOrderAddressMappingMapper addressMappingMapper;

    @Autowired
    private final DAddressHistorySyncResultProducer dAddressHistorySyncResultProducer;

    @Autowired
    private IDistributedLockManager distributedLockManager;

    @ConfigValue(key = "d_history_address_to_snapshot_rate_limit", defaultValue = "10")
    private Integer RATE_LIMIT;

    private RateLimiter processRateLimiter;

    @PostConstruct
    public void init() {
        processRateLimiter = RateLimiter.create(RATE_LIMIT);
    }

    public void syncDAddressHistoryToSnapshot(DAddressHistoryDto dAddressHistoryDto) throws InterruptedException {
        log.info("syncDHistoryToSnapshot start, param: {}", Jsons.writeToString(dAddressHistoryDto));
        if (Objects.isNull(dAddressHistoryDto) || Objects.isNull(dAddressHistoryDto.getData())) {
            log.warn("DAddressHistoryDto or data is null, skipping sync");
            return;
        }

        String orderId = dAddressHistoryDto.getData().getPlatformOrderId();
        Long waybillId = dAddressHistoryDto.getData().getId();
        if (Objects.isNull(orderId) || Objects.isNull(waybillId)) {
            log.error("Failed to get orderId: {} or waybillId: {}", orderId, waybillId);
            return;
        }

        log.info("syncDAddressHistoryToSnapshot start, orderId: {}, waybillId: {}", orderId, waybillId);

        Cat.logEvent("syncDAddressHistoryToSnapshot", "start",
                Message.SUCCESS, "orderId: " + orderId + ", waybillId: " + waybillId);

        processRateLimiter.acquire();

        Lock lock = distributedLockManager.getReentrantLock(orderId);
        if (lock.tryLock(3, TimeUnit.SECONDS)) {
            log.info("syncDAddressHistoryToSnapshot get lock success, orderId: {}", orderId);
            try {
                findAndUpdateAddressMapping(Long.valueOf(orderId), waybillId)
                        .ifPresent(this::sendSyncResponse);
            } finally {
                lock.unlock();
            }
        } else {
            log.error("Failed to get lock, orderId: {}", orderId, new BizException("Failed to get lock"));
        }
    }


    public Optional<HistoryOrderAddressMapping> findAndUpdateAddressMapping(Long orderId, Long waybillId) {
        List<HistoryOrderAddressMapping> mappings = getHistoryOrderAddressMappings(orderId);
        log.info("getHistoryOrderAddressMappings result: {}", Jsons.writeToString(mappings));

        // 在关联表里面一条数据都查不到，说明D端的地址跟C端的不对应
        if (mappings.isEmpty()) {
            log.error("No Address Mapping Found for orderId: {}", orderId);
            return Optional.empty();
        }

        // 关联表里面只有一条数据，说明D端和C端的数据是对应的
        if (mappings.size() == 1) {
            return handleSingleMapping(mappings.get(0), orderId, waybillId);
        }

        // 关联表里面有多于1条的数据，说明是大订单，有多个运单
        return handleMultipleMappings(mappings, orderId, waybillId);
    }

    private Optional<HistoryOrderAddressMapping> handleSingleMapping(HistoryOrderAddressMapping mapping, Long orderId, Long waybillId) {
        if (isWaybillIdNotSet(mapping)) {
            // 如果只有一条数据，并且对应waybillId没有写入，则更新后给D端发消息
            return updateMappingWithWaybillId(mapping, waybillId);
        } else if (isWaybillIdMatching(mapping, waybillId)) {
            // 如果已经更新过了，并且跟消息的waybillId一样，说明是一条重复消息，可忽略
            log.error("Already updated, ignore, orderId: {}, waybillId: {}", orderId, waybillId);
            return Optional.empty();
        } else {
            // 如果已经更新过了，并且跟消息的waybillId不一样，说明是一个大订单拆单，有多个运单
            return insertNewMapping(mapping.getAddressSnapshotCode(), orderId, waybillId);
        }
    }

    private Optional<HistoryOrderAddressMapping> handleMultipleMappings(List<HistoryOrderAddressMapping> mappings, Long orderId, Long waybillId) {
        // 如果关联表数据已经超过1条，说明是之前处理过的大订单，不应该出现waybillId没有更新过的情况
        if (containsNotUpdatedMappings(mappings)) {
            log.error("Not updated mappings found, orderId: {}, waybillId: {}", orderId, waybillId);
            return Optional.empty();
        }

        // 如果关联表里面有waybillId对应的记录，说明是重复消息
        if (containsUpdatedMappings(mappings, waybillId)) {
            log.error("Already updated, ignore, orderId: {}, waybillId: {}", orderId, waybillId);
            return Optional.empty();
        }

        List<String> addressSnapshotCodes = extractUniqueAddressSnapshotCodes(mappings);
        if (addressSnapshotCodes.size() != 1) {
            log.error("duplicated snapshot codes, orderId: {}, addressSnapshotCodes: {}",
                    orderId, Jsons.writeToString(addressSnapshotCodes));
            return Optional.empty();
        }

        return insertNewMapping(addressSnapshotCodes.get(0), orderId, waybillId);
    }

    private boolean isWaybillIdNotSet(HistoryOrderAddressMapping mapping) {
        return Objects.equals(mapping.getWaybillId(), 0L);
    }

    private boolean isWaybillIdMatching(HistoryOrderAddressMapping mapping, Long waybillId) {
        return Objects.equals(mapping.getWaybillId(), waybillId);
    }

    private boolean containsNotUpdatedMappings(List<HistoryOrderAddressMapping> mappings) {
        return mappings.stream().anyMatch(this::isWaybillIdNotSet);
    }

    private boolean containsUpdatedMappings(List<HistoryOrderAddressMapping> mappings, Long waybillId) {
        return mappings.stream().anyMatch(mapping -> isWaybillIdMatching(mapping, waybillId));
    }

    private List<String> extractUniqueAddressSnapshotCodes(List<HistoryOrderAddressMapping> mappings) {
        return mappings.stream()
                .map(HistoryOrderAddressMapping::getAddressSnapshotCode)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private Optional<HistoryOrderAddressMapping> updateMappingWithWaybillId(HistoryOrderAddressMapping mapping, Long waybillId) {
        mapping.setWaybillId(waybillId);
        mapping.setUtime(System.currentTimeMillis());
        if (addressMappingMapper.updateByPrimaryKeySelective(mapping) == 1) {
            log.info("updateMappingWithWaybillId success, mapping: {}", Jsons.writeToString(mapping));
            return Optional.of(mapping);
        }
        log.error("updateMappingWithWaybillId failed, mapping: {}", Jsons.writeToString(mapping));
        return Optional.empty();
    }

    private Optional<HistoryOrderAddressMapping> insertNewMapping(String addressSnapshotCode, Long orderId, Long waybillId) {
        HistoryOrderAddressMapping newMapping = new HistoryOrderAddressMapping();
        newMapping.setAddressSnapshotCode(addressSnapshotCode);
        newMapping.setOrderId(orderId);
        newMapping.setWaybillId(waybillId);
        newMapping.setCtime(System.currentTimeMillis());
        newMapping.setUtime(System.currentTimeMillis());
        if (addressMappingMapper.insert(newMapping) == 1) {
            log.info("insertNewMapping success, mapping: {}", Jsons.writeToString(newMapping));
            return Optional.of(newMapping);
        }
        log.error("insertNewMapping failed, mapping: {}", Jsons.writeToString(newMapping));
        return Optional.empty();
    }


    private List<HistoryOrderAddressMapping> getHistoryOrderAddressMappings(Long orderId) {
        HistoryOrderAddressMappingExample example = new HistoryOrderAddressMappingExample();
        example.createCriteria()
                .andOrderIdEqualTo(orderId);
        return addressMappingMapper.selectByExample(example);
    }


    private void sendSyncResponse(HistoryOrderAddressMapping mapping) {
        DAddressHistorySyncResponse response = new DAddressHistorySyncResponse();
        response.setAddressSnapshotCode(mapping.getAddressSnapshotCode());
        response.setWaybillId(mapping.getWaybillId());
        response.setCtime(mapping.getCtime());
        response.setUtime(mapping.getUtime());

        dAddressHistorySyncResultProducer.sendMsg(response);
    }
}
