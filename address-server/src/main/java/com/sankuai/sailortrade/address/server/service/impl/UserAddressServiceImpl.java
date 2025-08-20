package com.sankuai.sailortrade.address.server.service.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftClientProxy;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.meituan.i18n.client.TemplateParams;
import com.sankuai.meituan.i18n.constant.MRegion;
import com.sankuai.meituan.i18n.enums.BizLineEnum;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsAddressSearchPois;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsSearchFirstAddressView;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCityView;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCommonResponse;
import com.sankuai.sailor.delivery.lbs.thrift.vo.map.SailorMapGeoPoi;
import com.sankuai.sailor.delivery.lbs.thrift.vo.map.SailorMapGeoResult;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import com.sankuai.sailortrade.address.client.user.dto.AddressPopUpChoice;
import com.sankuai.sailortrade.address.client.user.dto.CheckDistancePoiDto;
import com.sankuai.sailortrade.address.client.user.dto.NamePhoneItem;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import com.sankuai.sailortrade.address.client.user.enums.ImgStatusEnum;
import com.sankuai.sailortrade.address.client.user.request.RelocationAddressRequest;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;

import com.sankuai.sailortrade.address.client.user.response.GetAddressPopUpDataResponse;
import com.sankuai.sailortrade.address.client.user.response.GetNearbyShopResponse;
import com.sankuai.sailortrade.address.client.user.response.JudgeServiceAreaResponse;
import com.sankuai.sailortrade.address.client.user.response.SaveOrUpdateUserAddressResponse;
import com.sankuai.sailortrade.address.client.user.response.*;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.AddressExtra;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressDetailsV2;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.configuration.I18nClientService;
import com.sankuai.sailortrade.address.server.constant.CommonConstant;
import com.sankuai.sailortrade.address.server.constant.ThreadPoolConstant;
import com.sankuai.sailortrade.address.server.constant.UserAddressConstant;
import com.sankuai.sailortrade.address.server.converter.ConverterHelper;
import com.sankuai.sailortrade.address.server.converter.UserAddressCheckDistanceConverter;
import com.sankuai.sailortrade.address.server.converter.UserAddressConverter;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.dao.UserAddressSnapshotDao;
import com.sankuai.sailortrade.address.server.dto.PopUpAddressDTO;
import com.sankuai.sailortrade.address.server.enums.AddressOperateType;
import com.sankuai.sailortrade.address.server.enums.AddressPopUpDataScene;
import com.sankuai.sailortrade.address.server.enums.AddressStructTypeEnum;
import com.sankuai.sailortrade.address.server.enums.I18nEnum;
import com.sankuai.sailortrade.address.server.enums.ImgItem;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mafka.producer.AddressRiskControlProducer;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.mcc.GraySwitchConfig;
import com.sankuai.sailortrade.address.server.remote.ContentSecurityRemoteService;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.remote.ScmRemoteService;
import com.sankuai.sailortrade.address.server.service.strategy.IUserAddressRegionHandler;
import com.sankuai.sailortrade.address.server.service.strategy.UserAddressBizLineHandlerFactory;
import com.sankuai.sailortrade.address.server.service.strategy.IUserAddressBizLineHandler;
import com.sankuai.sailortrade.address.server.service.SensitiveDataService;
import com.sankuai.sailortrade.address.server.service.UserAddressService;
import com.sankuai.sailortrade.address.server.service.strategy.UserAddressRegionHandlerFactory;
import com.sankuai.sailortrade.address.server.service.strategy.impl.DefaultUserAddressBizLineHandler;
import com.sankuai.sailortrade.address.server.service.strategy.impl.DefaultUserAddressRegionHandler;
import com.sankuai.sailortrade.address.server.utils.ApproximateGreaterThanDistance;
import com.sankuai.sailortrade.address.server.utils.CatConstant;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.IdGeneratorHelper;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import com.sankuai.sailortrade.address.server.utils.LionUtils;
import com.sankuai.sailortrade.address.server.utils.LoggerUtils;
import com.sankuai.sailortrade.address.server.utils.StreamUtil;
import com.sankuai.sailortrade.address.server.utils.*;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import com.sankuai.sailortrade.utils.FlowUtil;
import com.sankuai.sailortrade.utils.VersionUtil;
import com.util.LBSUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import com.sankuai.osgexhibition.product.consumer.portal.tservice.address.AddressTService;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.google.common.base.Preconditions.checkArgument;
import static com.sankuai.sailortrade.address.server.constant.UserAddressConstant.*;
import static com.sankuai.sailortrade.address.server.constant.UserAddressSchemaConstant.*;

@Service
@Slf4j
public class UserAddressServiceImpl implements UserAddressService {
    @Resource
    private UserAddressDao userAddressDao;
    @Resource
    private UserAddressSnapshotDao userAddressSnapshotDao;
    @Resource
    private ContentSecurityRemoteService contentSecurityRemoteService;
    @Resource
    private LbsRemoteService lbsRemoteService;
    @Resource
    private ScmRemoteService scmRemoteService;
    @Autowired
    private SensitiveDataService sensitiveDataService;
    @Autowired
    private DefaultUserAddressBizLineHandler userAddressBizLineHandler;
    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;
    @Autowired
    private UserAddressRegionHandlerFactory userAddressRegionHandlerFactory;
    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_osgexhibition_portal}",
            filterByServiceName = true, timeout = 1000)
    private AddressTService addressTService;

    @ConfigValue(key = "saveOrUpdateSkipCheckDeliveryArea", defaultValue = "false")
    private boolean saveOrUpdateSkipCheckDeliveryArea;

    @ConfigValue(key = "recommendAddressDistance", defaultValue = "500")
    private Integer recommendAddressDistance;

    @ConfigValue(key = "poiNameWhenOutOfService", defaultValue = "true")
    private boolean poiNameWhenOutOfService;

    /**
     * 地址反查距离校验版本控制
     */
    @ConfigValue(key = "user_address_check_distance_version", defaultValue = "1.3.200")
    private String userAddressCheckDistanceVersion;

    @Autowired
    private ConfigClient configClient;

    @Autowired
    private I18nClientService i18nClientService;

    @Autowired
    private AddressRiskControlProducer addressRiskControlProducer;

    @Autowired
    private IdGeneratorHelper idGeneratorHelper;

    @Autowired
    private UserAddressSchemaServiceImpl userAddressSchemaService;

    @Lazy
    @Autowired
    private UserAddressBizLineHandlerFactory userAddressBizLineHandlerFactory;

    @Autowired
    private DefaultUserAddressRegionHandler userAddressRegionHandler;

    @Override
    public SaveOrUpdateUserAddressResponse saveOrUpdateUserAddress(SaveUserAddressBo saveUserAddressBo) {
        //参数取值
        UserAddressBo userAddressBo = saveUserAddressBo.getUserAddressBo();
        SaveOrUpdateUserAddressRequest request = saveUserAddressBo.getSaveOrUpdateUserAddressRequest();
        int operateType = request.getOperateType();
        Long shopId = request.getShopId();
        String userLatitude = request.getUserLatitude();
        String userLongitude = request.getUserLongitude();
        Integer orderSource = request.getOrderSource();
        Integer checkDistanceFlag = request.getCheckDistanceFlag();

        //地址条数限制
        Boolean countLimitSwitch = LionKeyEnum.USER_ADDRESS_COUNT_LIMIT_SWITCH.getBooleanValue();
        if (countLimitSwitch && GraySwitchConfig.USER_ADDRESS_COUNT_LIMIT_GRAY_SWITCH.canShowNewBizEntry(userAddressBo.getUserId())) {
            List<UserAddress> userAddressInDBs = userAddressDao.getByUserId(userAddressBo.getUserId());
            Integer countLimit = LionKeyEnum.USER_ADDRESS_COUNT_LIMIT.getIntegerValue();
            if (operateType == AddressOperateType.SAVE.getOperateType() && userAddressInDBs.size() >= countLimit) {
                CatUtils.logCount(CatConstant.TYPE_ADDRESS_COUNT_OUT_LIMIT, ApiContextHelper.getCommonParam().getRegion());
                throw BizException.of(TRespCodeEnum.ADDRESS_OUT_COUNT_LIMIT, I18nClientHolder.basicClient.getText(TRespCodeEnum.ADDRESS_OUT_COUNT_LIMIT.getMsgI18nKey()));
            }
        }

        UserAddress userAddressInDB = userAddressDao.getByIdAndUserId(userAddressBo.getAddressId(), userAddressBo.getUserId());
        UserAddress userAddress = UserAddressConverter.INSTANCE.bo2Po(userAddressBo);

        assembleCityInfo(userAddress);

        Integer cityId = null;
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        String region = commonParam.getRegion();

        // isAddressStructDegrade开关在lion上已经失效
        if (configClient.isAddressStructDegrade()) {
            boolean posValid = org.springframework.util.StringUtils.hasText(userAddress.getLatitude())
                    && org.springframework.util.StringUtils.hasText(userAddress.getLongitude());
            // 根据地址信息拿cityId
            if (!configClient.isI18nDegrade() && posValid) {
                cityId = getCityId(userAddress);
                try {
                    if (cityId != null) {
                        region = MRegion.getRegionByCityId(cityId);
                    }
                } catch (RuntimeException e) {
                    log.error("#UserAddressServiceImpl.saveOrUpdateUserAddress#MRegion.getRegionByCityId error, cityId:{}", cityId, e);
                    throw BizException.of(TRespCodeEnum.OUT_OF_SERVICE_AREA, "");
                }
            }
            if (!saveOrUpdateSkipCheckDeliveryArea) {
                int fenchCityId = cityId == null ? 0 : cityId;
                boolean inService = lbsRemoteService.judgeUserInService(userAddressBo.getLatitude(), userAddressBo.getLongitude(), fenchCityId, region);
                if (!inService) {
                    throw BizException.of(TRespCodeEnum.OUT_OF_SERVICE_AREA, "");
                }
            }
        }

        SaveOrUpdateUserAddressResponse response = new SaveOrUpdateUserAddressResponse();
        if (shopId != null && shopId > 0) {
            List<UserAddressBo> userAddresses = new ArrayList<>();
            UserAddressBo tmpUserAddressBo = new UserAddressBo();
            tmpUserAddressBo.setAddressId(userAddressBo.getAddressId() == null ? Instant.now().toEpochMilli() : userAddressBo.getAddressId());
            tmpUserAddressBo.setLatitude(userAddressBo.getLatitude());
            tmpUserAddressBo.setLongitude(userAddressBo.getLongitude());
            userAddresses.add(tmpUserAddressBo);
            Integer commonParamCityId = StringUtils.isNotBlank(commonParam.getCityId()) ? Integer.parseInt(commonParam.getCityId()) : null;
            Set<Long> outOfDeliveryAreaAddressIds = lbsRemoteService.filterOutOfDeliveryAreaLocation(shopId, userAddresses, userLatitude, userLongitude, orderSource, commonParamCityId, commonParam.getRegion(), null);
            if (CollectionUtils.isNotEmpty(outOfDeliveryAreaAddressIds)) {
                throw BizException.of(TRespCodeEnum.OUT_OF_DELIVERY_AREA, "");
            }
        }

        Map<String, String> contentMap = new HashMap<>();
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getName())) {
            contentMap.put(CommonConstant.CONTACT_NAME, userAddressBo.getName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getAddressName())) {
            contentMap.put(CommonConstant.ADDRESS_NAME, userAddressBo.getAddressName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getUnitNumber())) {
            contentMap.put(CommonConstant.UNIT_NUMBER, userAddressBo.getUnitNumber());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getBuildingNumber())) {
            contentMap.put(CommonConstant.BUILDING_NUMBER, userAddressBo.getBuildingNumber());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getCustomLabelName())) {
            contentMap.put(CommonConstant.CUSTOM_LABEL_NAME, userAddressBo.getCustomLabelName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getAddressDetail())) {
            contentMap.put(CommonConstant.ADDRESS_DETAIL, userAddressBo.getAddressDetail());
        }

        List<String> extraSecurityFields = LionUtils.getListValue(LionKeyEnum.EXTRA_SECURITY_FIELDS.getKey());
        Map<String, Object> extraInfos = null;
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getExtra())) {
            extraInfos = Jsons.readFromString(userAddressBo.getExtra());
            if (CollectionUtils.isNotEmpty(extraSecurityFields)) {
                for (String field : extraSecurityFields) {
                    Object remark = extraInfos.get(field);
                    if (Objects.nonNull(remark) && org.springframework.util.StringUtils.hasText(remark.toString())) {
                        contentMap.put(field, remark.toString());
                    }
                }
            }
        }

        Map<String, Boolean> checkResultMap = contentSecurityRemoteService.contentSecurity(userAddressBo.getUserId(), region, contentMap);

        boolean extraSecurityFieldsRes = false;
        if (CollectionUtils.isNotEmpty(extraSecurityFields)) {
            for (String field : extraSecurityFields) {
                extraSecurityFieldsRes |= Objects.equals(Boolean.TRUE, checkResultMap.get(field));
            }
        }

        if (Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.CONTACT_NAME))
                || Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.ADDRESS_NAME))
                || Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.UNIT_NUMBER))
                || Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.BUILDING_NUMBER))
                || Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.ADDRESS_DETAIL))
                || extraSecurityFieldsRes
        ) {
            throw BizException.of(TRespCodeEnum.HAS_BAD_WORDS, I18nClientHolder.basicClient.getText(I18nEnum.INPUT_CONTENT_HAS_BAD_WORDS.getKey()));
        }

        //poi选点地址校验距离
        if (checkPoiByStructType(userAddressBo) && supportCheckPoiDistance(saveUserAddressBo, checkDistanceFlag)) {
            SailorCommonResponse<SailorCLbsSearchFirstAddressView> sailorCommonResponse = null;
            try {
                sailorCommonResponse = lbsRemoteService.verifyAddress(userAddressBo, region);
            } catch (Exception e) {
                //rpc异常降级为不校验距离
                log.error("verifyAddress 接口异常，地址反查降级，userAddressBo:{}", JSON.toJSONString(userAddressBo), e);
            }
            if (sailorCommonResponse != null && sailorCommonResponse.getCode() == 0 && sailorCommonResponse.getData() != null &&
                    sailorCommonResponse.getData().getPoi() != null) {
                SailorCLbsSearchFirstAddressView searchAddress = sailorCommonResponse.getData();
                //只校验返回数据150-1000米距离的地址
                if (searchAddress.getDirectDistance() >= LionKeyEnum.USER_ADDRESS_CHECK_DISTANCE_MIN_CONFIG.getIntegerValue()
                        && searchAddress.getDirectDistance() <= LionKeyEnum.USER_ADDRESS_CHECK_DISTANCE_MAX_CONFIG.getIntegerValue()) {
                    //打点
                    CatUtils.logCount(CatConstant.ACCORD_WITH_CHECK_DISTANCE_CHECK, region);
                    SailorCLbsAddressSearchPois poi = searchAddress.getPoi();
                    SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressResponse = new SaveOrUpdateUserAddressResponse();
                    saveOrUpdateUserAddressResponse.setCheckDistancePoiDto(UserAddressCheckDistanceConverter.INSTANCE.boToDto(poi));
                    //命中灰度
                    if (GraySwitchConfig.USER_ADDRESS_STRUCT_V3_CHECK_DISTANCE_GRAY_SWITCH.canShowNewBizEntry(userAddressBo.getUserId())) {
                        buildStructAddress(saveOrUpdateUserAddressResponse.getCheckDistancePoiDto(), lbsRemoteService.getGeoAddress(poi, region));
                    }
                    saveOrUpdateUserAddressResponse.setPopTitle(I18nClientHolder.basicClient.getText(I18nEnum.ADDRESS_CHECK_POP_TITLE.getKey()));
                    int distance = searchAddress.getDirectDistance();
                    Map<String, Object> params = Maps.newHashMap();
                    params.put("distance", distance);
                    saveOrUpdateUserAddressResponse.setRecognizePrompt(I18nClientHolder.basicClient.getText(I18nEnum.ADDRESS_CHECK_RECOGNIZE_PROMPT.getKey(), new TemplateParams.Builder().with(params).build()));
                    throw BizException.of(TRespCodeEnum.ADDRESS_CHECK_DISTANCE, "", saveOrUpdateUserAddressResponse);
                }
            }
        }

        // 提单页交餐备注场景
        if (request.getSaveScene() == UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            userAddress.setStructType(Objects.nonNull(userAddressInDB) ? userAddressInDB.getStructType() : null);
        }

        // 非提单页填备注场景
        if (!configClient.isDegradeForImgLabel() && request.getSaveScene() != UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            // 标签、图片信息写入extra
            extraInfos.put(CommonConstant.LABEL_TYPE, userAddressBo.getLabelType());
            extraInfos.put(CommonConstant.CUSTOM_LABEL_NAME, userAddressBo.getCustomLabelName());
            extraInfos.put(CommonConstant.IMGS, buildExtraImg(userAddressBo, userAddressInDB));
            userAddress.setExtra(Jsons.writeToString(extraInfos));
        }

        //operateType 1 新增 2 更新
        if (operateType == AddressOperateType.SAVE.getOperateType() && userAddressInDB == null) {
            long now = Instant.now().toEpochMilli();
            userAddress.setLastUseTime(0L);
            userAddress.setCtime(now);
            userAddress.setUtime(now);
            userAddress.setValid(true);
            userAddressDao.insert(userAddress);
            sensitiveDataService.sensitiveDataReadHandle(userAddress);

            // 变更记录埋点
            LoggerUtils.loggerUserAddressChangeLog(userAddress);

            response.setUserAddress(UserAddressConverter.INSTANCE.bo2Dto(ConverterHelper.convertPo2Bo(userAddress, configClient.getLabelType2Icon(), configClient.getBlackImgUrls())));
            response.setAddressId(String.valueOf(userAddress.getId()));
        } else if (operateType == AddressOperateType.UPDATE.getOperateType() || userAddressInDB != null) {
            if (userAddressInDB == null) {
                throw new IllegalArgumentException("");
            }
            userAddress.setUtime(Instant.now().toEpochMilli());
            userAddressDao.updateById(userAddress);
            sensitiveDataService.sensitiveDataReadHandle(userAddress);

            // 变更记录埋点
            LoggerUtils.loggerUserAddressChangeLog(userAddress);

            response.setUserAddress(UserAddressConverter.INSTANCE.bo2Dto(ConverterHelper.convertPo2Bo(userAddress, configClient.getLabelType2Icon(), configClient.getBlackImgUrls())));
            response.setAddressId(String.valueOf(userAddress.getId()));
        }
        // 图片送审
        imgRiskCheck(response, userAddress.getUserId(), ApiContextHelper.getCommonParam(), userAddressBo);
        CatUtils.catMetric(CatConstant.TYPE_ADDRESS_STRUCT, String.valueOf(userAddressBo.getStructType()), 1);
        CatUtils.monitorLogBatchEvent("save_address_scene", String.valueOf(request.getSaveScene()), 1, 0, response.getUserAddress().getRegion());
        CatUtils.reportSaveAddress(ApiContextHelper.getCommonParam());
        CatUtils.catMetric("save_address_type", String.valueOf(operateType), 1, response.getUserAddress().getRegion());
        return response;
    }

    public void checkAddressCountLimit(UserAddressBo userAddressBo, int operateType) throws BizException {
        List<UserAddress> userAddressInDBs = userAddressDao.getByUserId(userAddressBo.getUserId());
        Integer countLimit = LionKeyEnum.USER_ADDRESS_COUNT_LIMIT.getIntegerValue();
        if (operateType == AddressOperateType.SAVE.getOperateType() && userAddressInDBs.size() >= countLimit) {
            CatUtils.logCount(CatConstant.TYPE_ADDRESS_COUNT_OUT_LIMIT, ApiContextHelper.getCommonParam().getRegion());
            throw BizException.of(TRespCodeEnum.ADDRESS_OUT_COUNT_LIMIT, I18nClientHolder.basicClient.getText(TRespCodeEnum.ADDRESS_OUT_COUNT_LIMIT.getMsgI18nKey()));
        }
    }

    public void checkContentSecurity(UserAddressBo userAddressBo, String region) throws BizException {
        Map<String, String> contentMap = new HashMap<>();
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getName())) {
            contentMap.put(CommonConstant.CONTACT_NAME, userAddressBo.getName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getAddressName())) {
            contentMap.put(CommonConstant.ADDRESS_NAME, userAddressBo.getAddressName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getUnitNumber())) {
            contentMap.put(CommonConstant.UNIT_NUMBER, userAddressBo.getUnitNumber());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getBuildingNumber())) {
            contentMap.put(CommonConstant.BUILDING_NUMBER, userAddressBo.getBuildingNumber());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getCustomLabelName())) {
            contentMap.put(CommonConstant.CUSTOM_LABEL_NAME, userAddressBo.getCustomLabelName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getAddressDetail())) {
            contentMap.put(CommonConstant.ADDRESS_DETAIL, userAddressBo.getAddressDetail());
        }
        // gcc+mega 结构化地址新增需要检查字段
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getDetailsV2())) {
            addStructuredSecurityFields(userAddressBo, contentMap);
        }
        List<String> extraSecurityFields = LionUtils.getListValue(LionKeyEnum.EXTRA_SECURITY_FIELDS.getKey());
        Map<String, Object> extraInfos = null;
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getExtra())) {
            extraInfos = Jsons.readFromString(userAddressBo.getExtra());
            if (CollectionUtils.isNotEmpty(extraSecurityFields)) {
                for (String field : extraSecurityFields) {
                    Object remark = extraInfos.get(field);
                    if (Objects.nonNull(remark) && org.springframework.util.StringUtils.hasText(remark.toString())) {
                        contentMap.put(field, remark.toString());
                    }
                }
            }
        }

        Map<String, Boolean> checkResultMap = contentSecurityRemoteService.contentSecurity(userAddressBo.getUserId(), region, contentMap);

        boolean extraSecurityFieldsRes = false;
        if (CollectionUtils.isNotEmpty(extraSecurityFields)) {
            for (String field : extraSecurityFields) {
                extraSecurityFieldsRes |= Objects.equals(Boolean.TRUE, checkResultMap.get(field));
            }
        }

        boolean contactSecurityFieldsRes = false;
        for (Map.Entry<String, Boolean> entry : checkResultMap.entrySet()) {
            if (Boolean.TRUE.equals(entry.getValue())) {
                contactSecurityFieldsRes = true;
                break;
            }
        }
        if (contactSecurityFieldsRes || extraSecurityFieldsRes) {
            CatUtils.catMetric("fail_security_check", String.valueOf(userAddressBo.getUserId()), 1, region);
            log.error("checkContentSecurity fail, userId={}, region={}", userAddressBo.getUserId(), region);
            throw BizException.of(TRespCodeEnum.HAS_BAD_WORDS, I18nClientHolder.basicClient.getText(I18nEnum.INPUT_CONTENT_HAS_BAD_WORDS.getKey()));
        }
    }

    private void addStructuredSecurityFields(UserAddressBo userAddressBo, Map<String, String> contentMap) {
        // 拼接所有detailsV2用户填写字段，一次性送审
        UserAddressDetailsV2 detailsV2 = UserAddressDetailsV2.fromJson(userAddressBo.getDetailsV2());
        String detailsV2WholeStr = userAddressSchemaService.formatAddressForContentSecurity(detailsV2);
        if (StringUtils.isNotBlank(detailsV2WholeStr)) {
            contentMap.put(CommonConstant.detailsV2WholeStr, detailsV2WholeStr);
        }
    }

    public void checkPoiDistance(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, String region) throws BizException {
        SaveOrUpdateUserAddressRequest request = saveUserAddressBo.getSaveOrUpdateUserAddressRequest();
        // 判断AddressName, LBS, LBS附近同名的POI 是否匹配逻辑，详情参考https://km.sankuai.com/collabpage/2600362829 视频
        if (checkPoiByStructType(userAddressBo) && supportCheckPoiDistance(saveUserAddressBo, request.getCheckDistanceFlag())) {
            SailorCommonResponse<SailorCLbsSearchFirstAddressView> sailorCommonResponse = null;
            try {
                CatUtils.catMetric("verifyAddress times", String.valueOf(userAddressBo.getUserId()), 1, region);
                // 输入经纬度和大厦名称，返回第一个匹配的POI
                sailorCommonResponse = lbsRemoteService.verifyAddress(userAddressBo, region);
            } catch (Exception e) {
                //rpc异常降级为不校验距离
                log.error("verifyAddress 接口异常，地址反查降级，userAddressBo:{}", JSON.toJSONString(userAddressBo), e);
                return;
            }
            throwIfValidPoiExists(sailorCommonResponse, userAddressBo, region);
        }
    }

    public void throwIfValidPoiExists(SailorCommonResponse<SailorCLbsSearchFirstAddressView> sailorCommonResponse, UserAddressBo userAddressBo, String region) throws BizException {
        // 校验第一个匹配的POI与用户选择地址的距离是否在150-1000m范围内，“是” 则提醒用户修改选择地址为该POI
        if (sailorCommonResponse != null && sailorCommonResponse.getCode() == 0 && sailorCommonResponse.getData() != null &&
                sailorCommonResponse.getData().getPoi() != null) {
            SailorCLbsSearchFirstAddressView searchAddress = sailorCommonResponse.getData();
            // 统计返回数据中有150m内地址的次数
            if (searchAddress.getDirectDistance() < LionKeyEnum.USER_ADDRESS_CHECK_DISTANCE_MIN_CONFIG.getIntegerValue()) {
                CatUtils.catMetric("exists poi in 150m", String.valueOf(userAddressBo.getUserId()), 1, region);
            }

            //只校验返回数据150-1000米距离的地址
            if (searchAddress.getDirectDistance() >= LionKeyEnum.USER_ADDRESS_CHECK_DISTANCE_MIN_CONFIG.getIntegerValue()
                    && searchAddress.getDirectDistance() <= LionKeyEnum.USER_ADDRESS_CHECK_DISTANCE_MAX_CONFIG.getIntegerValue()) {
                //打点
                CatUtils.logCount(CatConstant.ACCORD_WITH_CHECK_DISTANCE_CHECK, region);
                SailorCLbsAddressSearchPois poi = searchAddress.getPoi();
                SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressResponse = new SaveOrUpdateUserAddressResponse();
                saveOrUpdateUserAddressResponse.setCheckDistancePoiDto(UserAddressCheckDistanceConverter.INSTANCE.boToDto(poi));

                CatUtils.catMetric("getGeoAddress times", String.valueOf(userAddressBo.getUserId()), 1, region);
                buildStructAddress(saveOrUpdateUserAddressResponse.getCheckDistancePoiDto(), lbsRemoteService.getGeoAddress(poi, region));

                saveOrUpdateUserAddressResponse.setPopTitle(I18nClientHolder.basicClient.getText(I18nEnum.ADDRESS_CHECK_POP_TITLE.getKey()));
                int distance = searchAddress.getDirectDistance();
                Map<String, Object> params = Maps.newHashMap();
                params.put("distance", distance);
                saveOrUpdateUserAddressResponse.setRecognizePrompt(I18nClientHolder.basicClient.getText(I18nEnum.ADDRESS_CHECK_RECOGNIZE_PROMPT.getKey(), new TemplateParams.Builder().with(params).build()));
                throw BizException.of(TRespCodeEnum.ADDRESS_CHECK_DISTANCE, "", saveOrUpdateUserAddressResponse);
            }
        }
    }

    private String buildAdminList(UserAddress inputUserAddress, UserAddress existUserAddressInDB, int saveScene) {
        if (saveScene == UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            return existUserAddressInDB.getAdminList();
        }
        if (StringUtils.isNotBlank(inputUserAddress.getAdminList())) {
            return inputUserAddress.getAdminList();
        }

        String latitude = inputUserAddress.getLatitude();
        String longitude = inputUserAddress.getLongitude();

        SailorCityView sailorCityView = lbsRemoteService.queryCityInfo(latitude, longitude);
        if (sailorCityView == null) {
            log.error("SailorCityView is null for latitude: {}, longitude: {}", latitude, longitude);
            if (existUserAddressInDB != null) {
                return existUserAddressInDB.getAdminList();
            }
            return "";
        }

        List<AddressAdmin> addressAdminList = new ArrayList<>();
        boolean hasMissingFields = false;

        if (!addAddressAdmin(addressAdminList, sailorCityView.getProvinceId(), 1, latitude, longitude, "Province ID")) {
            hasMissingFields = true;
        }
        if (!addAddressAdmin(addressAdminList, sailorCityView.getCityId(), 2, latitude, longitude, "City ID")) {
            hasMissingFields = true;
        }
        if (!addAddressAdmin(addressAdminList, sailorCityView.getDistrictId(), 3, latitude, longitude, "District ID")) {
            hasMissingFields = true;
        }

        if (!hasMissingFields && !addressAdminList.isEmpty()) {
            return Jsons.writeToString(addressAdminList);
        } else {
            log.error("AddressAdminList has missing fields or is empty, not setting to existUserAddressInDB");
        }
        return "";
    }

    private boolean addAddressAdmin(List<AddressAdmin> addressAdminList, Long name, int level, String latitude, String longitude, String idType) {
        if (name == null) {
            log.error("{} is null for latitude: {}, longitude: {}", idType, latitude, longitude);
            return false;
        } else {
            AddressAdmin admin = new AddressAdmin();
            admin.setName(String.valueOf(name));
            admin.setLevel(level);
            addressAdminList.add(admin);
            return true;
        }
    }

    private String buildExtraInfo(SaveOrUpdateUserAddressRequest request, UserAddress existUserAddressInDB, UserAddressBo userAddressBo) {
        // 非提单页填备注场景
        Map<String, Object> inputExtraInfos = new HashMap<>();
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getExtra())) {
            inputExtraInfos = Jsons.readFromString(userAddressBo.getExtra());
        }
        if (request.getSaveScene() != UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            // 标签、图片信息写入extra
            inputExtraInfos.put(CommonConstant.LABEL_TYPE, userAddressBo.getLabelType());
            inputExtraInfos.put(CommonConstant.CUSTOM_LABEL_NAME, userAddressBo.getCustomLabelName());
            inputExtraInfos.put(CommonConstant.IMGS, buildExtraImgItems(existUserAddressInDB, userAddressBo, request.getOperateType()));
        }
        return mergeAndUpdateExtraInfo(inputExtraInfos, existUserAddressInDB, userAddressBo, request.getSaveScene(), request.getOperateType());
    }

    private String mergeAndUpdateExtraInfo(Map<String, Object> inputExtraInfos, UserAddress existUserAddressInDB, UserAddressBo userAddressBo, int saveScene, Integer operateType) {
        if (Objects.equals(operateType, AddressOperateType.SAVE.getOperateType())) {
            return Jsons.writeToString(inputExtraInfos);
        }
        Map<String, Object> existExtraInfos = new HashMap<>();
        if (org.springframework.util.StringUtils.hasText(existUserAddressInDB.getExtra())) {
            existExtraInfos = Jsons.readFromString(existUserAddressInDB.getExtra());
        }

        // 创建一个新的Map来存储合并后的结果
        Map<String, Object> mergedExtraInfos = new HashMap<>(existExtraInfos);

        StringBuilder logBuilder = new StringBuilder();

        // 检查现有字段是否在输入中不存在或为空，并记录缺失的字段
        existExtraInfos.forEach((existKey, existValue) -> {
            checkAndLogFieldMissing(existKey, existValue, inputExtraInfos, logBuilder);
        });

        // 新的输入值，并合并到结果中
        inputExtraInfos.forEach((inputKey, inputValue) -> {
            // 提单页交餐备注场景不更新图片
            if (saveScene != UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE || !inputKey.equals(CommonConstant.IMGS)) {
                if (StringUtils.isNotBlank(inputKey)) {
                    mergedExtraInfos.put(inputKey, inputValue);
                }
            }
        });
        if (logBuilder.length() > 0) {
            log.warn("Warning!!! SaveUserAddressExtra userId={}, addressId={}, Missing field in inputExtra: {}",
                    userAddressBo.getUserId(), userAddressBo.getAddressId(), logBuilder.toString());
        }

        return Jsons.writeToString(mergedExtraInfos);
    }

    private void checkAndLogFieldMissing(String existKey, Object existValue, Map<String, Object> inputExtraInfos, StringBuilder logBuilder) {
        boolean isFieldMissing = false;
        String missingReason = "";
        Object inputValue = inputExtraInfos.get(existKey);

        if (!inputExtraInfos.containsKey(existKey)) {
            isFieldMissing = true;
            missingReason = "key_missing";
        } else if (inputValue == null) {
            isFieldMissing = true;
            missingReason = "null_value";
        } else if (inputValue instanceof String
                && StringUtils.isEmpty((String)inputValue)
                && existValue instanceof String
                && !StringUtils.isEmpty((String)existValue)) {
            isFieldMissing = true;
            missingReason = "input_empty_string";
        }

        if (isFieldMissing) {
            logBuilder.append(String.format("Field '%s' is %s: exist=%s, input=%s\n",
                    existKey, missingReason, existValue, inputValue));
        }
    }

    private List<ImgItem> buildExtraImgItems(UserAddress existUserAddressInDB, UserAddressBo userAddressBo, Integer operateType) {
        /**
         *  insert
         */
        if (Objects.equals(operateType, AddressOperateType.SAVE.getOperateType())) {
            List<String> inputImgUrls = userAddressBo.getImgs();
            return buildImgItemsForInsert(inputImgUrls);
        }
        /**
         *  update
         */
        return buildImgItemsForUpdate(existUserAddressInDB, userAddressBo);
    }

    private List<ImgItem> buildImgItemsForInsert(List<String> inputImgUrls) {
        if (CollectionUtils.isEmpty(inputImgUrls)) {
            return Collections.emptyList();
        }
        return inputImgUrls.stream()
                .map(url -> {
                    ImgItem imgItem = new ImgItem();
                    imgItem.setStatus(ImgStatusEnum.WAITING_AUDIT.getCode());
                    imgItem.setUrl(url);
                    return imgItem;
                })
                .collect(Collectors.toList());
    }

    private List<ImgItem> buildImgItemsForUpdate(UserAddress existUserAddressInDB, UserAddressBo userAddressBo) {
        AddressExtra existAddressExtra = Optional.ofNullable(Jsons.parse(existUserAddressInDB.getExtra(), AddressExtra.class))
                .orElse(new AddressExtra());
        List<ImgItem> existImgItems = CollectionUtils.isNotEmpty(existAddressExtra.getImgs()) ? existAddressExtra.getImgs() : Lists.newArrayList();
        List<String> inputImgUrls = userAddressBo.getImgs();

        // 打日志，便于恢复数据
        logMissingImages(existImgItems, inputImgUrls, userAddressBo);

        // 如果 inputImgUrls 为空, 直接返回
        if (CollectionUtils.isEmpty(inputImgUrls)) {
            return Collections.emptyList();
        }

        // 构建图片状态映射
        Map<String, Integer> imgUrl2Status = existImgItems.stream()
                .filter(x -> Objects.nonNull(x.getStatus()) && Objects.nonNull(x.getUrl()))
                .collect(Collectors.toMap(ImgItem::getUrl, ImgItem::getStatus, (x, y) -> x));

        return inputImgUrls.stream()
                .map(url -> {
                    ImgItem imgItem = new ImgItem();
                    int status = imgUrl2Status.getOrDefault(url, ImgStatusEnum.WAITING_AUDIT.getCode());
                    imgItem.setStatus(status);
                    imgItem.setUrl(url);
                    return imgItem;
                })
                .collect(Collectors.toList());
    }

    private void logMissingImages(List<ImgItem> existImgItems, List<String> inputImgUrls, UserAddressBo userAddressBo) {
        Set<String> inputImgUrlsSet = new HashSet<>(inputImgUrls);
        StringBuilder logBuilder = new StringBuilder();
        existImgItems.stream()
                .filter(imgItem -> !inputImgUrlsSet.contains(imgItem.getUrl()))
                .forEach(imgItem -> logBuilder.append(String.format("Missing image: url=%s, status=%d\n", imgItem.getUrl(), imgItem.getStatus())));

        if (logBuilder.length() > 0) {
            log.warn("Warning!!! SaveUserAddressExtra userId={}, addressId={}, Missing images in inputImgItems:\n{}",
                    userAddressBo.getUserId(), userAddressBo.getAddressId(), logBuilder.toString());
        }
    }

    private void checkAndLogInternational(UserAddress inputUserAddress, UserAddressBo userAddressBo) {
        Map<String, Object> inputInternationalInfo = new HashMap<>();
        if (org.springframework.util.StringUtils.hasText(inputUserAddress.getInternational())) {
            inputInternationalInfo = Jsons.readFromString(inputUserAddress.getInternational());
        }

        Set<String> internationalKeys = new HashSet<>();
        internationalKeys.add("r");
        internationalKeys.add("l");
        internationalKeys.add("t");
        internationalKeys.add("c");

        for (Map.Entry<String, Object> entry : inputInternationalInfo.entrySet()) {
            String key = entry.getKey();
            if (!internationalKeys.contains(key) || inputInternationalInfo.get(key) == null || "".equals(inputInternationalInfo.get(key))) {
                log.error("Missing or empty field in international: {}， userId = {}, addressId = {}", key, userAddressBo.getUserId(), userAddressBo.getAddressId());
            }
        }
    }

    @Override
    public SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressWithSnapshot(SaveUserAddressBo saveUserAddressBo) throws TException {
        //参数取值
        UserAddressBo userAddressBo = saveUserAddressBo.getUserAddressBo();
        SaveOrUpdateUserAddressRequest request = saveUserAddressBo.getSaveOrUpdateUserAddressRequest();
        int operateType = request.getOperateType();
        Long shopId = request.getShopId();
        String userLatitude = request.getUserLatitude();
        String userLongitude = request.getUserLongitude();
        Integer orderSource = request.getOrderSource();
        Integer checkDistanceFlag = request.getCheckDistanceFlag();

        Map<String, Object> extraInfos = null;
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getExtra())) {
            extraInfos = Jsons.readFromString(userAddressBo.getExtra());
        }
        saveCheck(saveUserAddressBo, userAddressBo, operateType, shopId, userLatitude, userLongitude, orderSource, checkDistanceFlag, extraInfos);

        SaveOrUpdateUserAddressResponse response = new SaveOrUpdateUserAddressResponse();
        UserAddress userAddressInDB = userAddressDao.getByIdAndUserId(userAddressBo.getAddressId(), userAddressBo.getUserId());
        UserAddress userAddress = UserAddressConverter.INSTANCE.bo2Po(userAddressBo);

        // 提单页交餐备注场景
        if (request.getSaveScene() == UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            userAddress.setStructType(Objects.nonNull(userAddressInDB) ? userAddressInDB.getStructType() : null);
            userAddress.setAdminList(Objects.nonNull(userAddressInDB) ? userAddressInDB.getAdminList() : null);
            userAddress.setBizLine(Objects.nonNull(userAddressInDB) ? userAddressInDB.getBizLine() : BizLineEnum.KFOOD.getCode());
        }

        // 非提单页填备注场景
        if (request.getSaveScene() != UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            // 标签、图片信息写入extra
            extraInfos.put(CommonConstant.LABEL_TYPE, userAddressBo.getLabelType());
            extraInfos.put(CommonConstant.CUSTOM_LABEL_NAME, userAddressBo.getCustomLabelName());
            extraInfos.put(CommonConstant.IMGS, buildExtraImg(userAddressBo, userAddressInDB));
            userAddress.setExtra(Jsons.writeToString(extraInfos));
        }

        assembleCityInfo(userAddress);

        // insert时设置bizLine
        if (Objects.equals(request.getOperateType(), AddressOperateType.SAVE.getOperateType()) && userAddressInDB == null) {
            userAddress.setBizLine(request.getBizLine());
        }
        userAddress.setCustomerType(UserAddressConstant.C_Customer);

        userAddress.setAddressSnapshotCode(idGeneratorHelper.generateId());
        // 保存user_address、新增快照记录user_address_snapshot
        userAddressSnapshotDao.saveAddressWithSnapshot(operateType, userAddress, userAddressInDB);

        sensitiveDataService.sensitiveDataReadHandle(userAddress);
        // 变更记录埋点
        LoggerUtils.loggerUserAddressChangeLog(userAddress);
        response.setUserAddress(UserAddressConverter.INSTANCE.bo2Dto(ConverterHelper.convertPo2Bo(userAddress, configClient.getLabelType2Icon(), configClient.getBlackImgUrls())));
        response.setAddressId(String.valueOf(userAddress.getId()));

        // 图片送审
        imgRiskCheck(response, userAddress.getUserId(), ApiContextHelper.getCommonParam(), userAddressBo, userAddress.getAddressSnapshotCode());
        CatUtils.catMetric(CatConstant.TYPE_ADDRESS_STRUCT, String.valueOf(userAddressBo.getStructType()), 1);
        CatUtils.monitorLogBatchEvent("save_address_scene", String.valueOf(request.getSaveScene()), 1, 0, response.getUserAddress().getRegion());
        CatUtils.catMetric("save_address_type", String.valueOf(operateType), 1, response.getUserAddress().getRegion());
        return response;
    }

    @Override
    public SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressWithSnapshotV2(SaveOrUpdateUserAddressRequest request) throws TException, GeneralSecurityException {
        // 打印公参日志
        log.info("saveOrUpdateUserAddressWithSnapshotV2 apiCommonParam:{}",
                Jsons.writeToString(ApiContextHelper.getCommonParam()));
        // 请求参数校验
        userAddressBizLineHandler.commonCheckParam(request);

        // 入口埋点, 区分小象 Or Keeta流量
        String bizLine = request.getBizLine();
        CatUtils.catMetric("save_bizLine_type", String.valueOf(bizLine), 1);

        //参数取值
        UserAddressDto userAddressDto = request.getUserAddress();
        int operateType = request.getOperateType();
        int saveScene = request.getSaveScene();
        UserAddressBo userAddressBo = UserAddressConverter.INSTANCE.dto2Bo(userAddressDto);
        UserAddress existUserAddressInDB = userAddressDao.getByIdAndUserId(userAddressBo.getAddressId(), userAddressBo.getUserId());
        UserAddress inputUserAddress = UserAddressConverter.INSTANCE.bo2Po(userAddressBo);

        SaveUserAddressBo saveUserAddressBo = new SaveUserAddressBo();
        saveUserAddressBo.setUserAddressBo(userAddressBo);
        saveUserAddressBo.setSaveOrUpdateUserAddressRequest(request);

        // 校验地址，如果不合理抛异常
        userAddressBizLineHandler.commonSaveCheck(request, existUserAddressInDB, userAddressBo, operateType);

        // 分bizLine执行特殊校验，主要校验不同bizLine的lbs
        IUserAddressBizLineHandler IUserAddressBizLineHandler = userAddressBizLineHandlerFactory.getService(bizLine);
        IUserAddressBizLineHandler.specificSaveCheck(saveUserAddressBo, userAddressBo, operateType);

        // 生成userAddressPo，所有逻辑放在一个函数，然后一次性insert
        UserAddress userAddressPo = buildUserAddressPo(request, inputUserAddress, existUserAddressInDB, userAddressBo, saveScene);

        // 处理敏感字段，敏感字段在db中不存储明文
        sensitiveDataService.sensitiveDataWriteHandle(userAddressPo);

        // 保存user_address、新增快照记录user_address_snapshot
        userAddressSnapshotDao.saveAddressWithSnapshotV2(operateType, userAddressPo);

        // 处理过的Po已经没有明文字段，需要把密文统一处理后再返回给前端
        sensitiveDataService.sensitiveDataReadHandle(userAddressPo);

        SaveOrUpdateUserAddressResponse response = new SaveOrUpdateUserAddressResponse();

        // 变更记录埋点
        LoggerUtils.loggerUserAddressChangeLog(userAddressPo);
        response.setUserAddress(UserAddressConverter.INSTANCE.bo2Dto(ConverterHelper.convertPo2BoV2(userAddressPo, null)));
        response.setAddressId(String.valueOf(userAddressPo.getId()));

        // 图片送审
        imgRiskCheck(response, userAddressPo.getUserId(), ApiContextHelper.getCommonParam(), userAddressBo, userAddressPo.getAddressSnapshotCode());

        CatUtils.catMetric(CatConstant.TYPE_ADDRESS_STRUCT, String.valueOf(userAddressBo.getStructType()), 1);
        CatUtils.monitorLogBatchEvent("save_address_scene_V2", String.valueOf(request.getSaveScene()), 1, 0, response.getUserAddress().getRegion());
        CatUtils.catMetric("save_address_type_V2", String.valueOf(operateType), 1, response.getUserAddress().getRegion());
        CatUtils.reportSaveOrUpdateUserAddressV2("save_user_address_snapshot_V2", request);
        return response;
    }

    public UserAddress buildUserAddressPo(SaveOrUpdateUserAddressRequest request, UserAddress inputUserAddress, UserAddress existUserAddressInDB, UserAddressBo userAddressBo, int saveScene) throws TException, GeneralSecurityException {
        /**
         *  insert
         */
        if (Objects.equals(request.getOperateType(), AddressOperateType.SAVE.getOperateType())) {
            Optional.ofNullable(buildAdminList(inputUserAddress, null, saveScene)).ifPresent(inputUserAddress::setAdminList);
            Optional.ofNullable(buildExtraInfo(request, null, userAddressBo)).ifPresent(inputUserAddress::setExtra);
            // 检查internation字段 bo2Po已经设置了值
            checkAndLogInternational(inputUserAddress, userAddressBo);
            inputUserAddress.setBizLine(request.getBizLine());
            inputUserAddress.setCustomerType(UserAddressConstant.C_Customer);
            inputUserAddress.setAddressSnapshotCode(idGeneratorHelper.generateId());
            inputUserAddress.setRegion(ApiContextHelper.getCommonParam().getRegion());
            inputUserAddress.setStructType(userAddressBo.getStructType());

            // byRegion需要做的特殊加密处理，HK SA默认空实现
            IUserAddressRegionHandler userAddressRegionHandler = userAddressRegionHandlerFactory.getHandler(ApiContextHelper.getCommonParam().getRegion());
            userAddressRegionHandler.encryptDetailsV2(inputUserAddress, userAddressBo);
            return inputUserAddress;
        }

        /**
         *  update
         */

        // 保留 id , userId 不应被覆盖
        Long id = existUserAddressInDB.getId();
        Long userId = existUserAddressInDB.getUserId();

        // 逐个检查并更新字段
        Optional.ofNullable(inputUserAddress.getName()).ifPresent(existUserAddressInDB::setName);
        Optional.ofNullable(inputUserAddress.getGenderId()).ifPresent(existUserAddressInDB::setGenderId);
        Optional.ofNullable(inputUserAddress.getInterCode()).ifPresent(existUserAddressInDB::setInterCode);
        Optional.ofNullable(inputUserAddress.getPhone()).ifPresent(existUserAddressInDB::setPhone);
        Optional.ofNullable(inputUserAddress.getAddressName()).ifPresent(existUserAddressInDB::setAddressName);
        Optional.ofNullable(inputUserAddress.getHouseNumber()).ifPresent(existUserAddressInDB::setHouseNumber);
        Optional.ofNullable(inputUserAddress.getUnitNumber()).ifPresent(existUserAddressInDB::setUnitNumber);
        Optional.ofNullable(inputUserAddress.getBuildingNumber()).ifPresent(existUserAddressInDB::setBuildingNumber);
        Optional.ofNullable(inputUserAddress.getAddressLocation()).ifPresent(existUserAddressInDB::setAddressLocation);
        Optional.ofNullable(inputUserAddress.getLatitude()).ifPresent(existUserAddressInDB::setLatitude);
        Optional.ofNullable(inputUserAddress.getLongitude()).ifPresent(existUserAddressInDB::setLongitude);
        Optional.ofNullable(inputUserAddress.getAddressSource()).ifPresent(existUserAddressInDB::setAddressSource);
        Optional.ofNullable(inputUserAddress.getLastUseTime()).ifPresent(existUserAddressInDB::setLastUseTime);
        Optional.ofNullable(inputUserAddress.getCtime()).ifPresent(existUserAddressInDB::setCtime);
        Optional.ofNullable(inputUserAddress.getUtime()).ifPresent(existUserAddressInDB::setUtime);
        Optional.ofNullable(inputUserAddress.getValid()).ifPresent(existUserAddressInDB::setValid);
        Optional.ofNullable(inputUserAddress.getAddressDetail()).ifPresent(existUserAddressInDB::setAddressDetail);
        // C端接口进来都是C端用户
        existUserAddressInDB.setCustomerType(UserAddressConstant.C_Customer);

        if (!Objects.equals(request.getSaveScene(), UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE)) {
            // 除提单页交餐备注外场景才修改structType, 提单页交餐备注不传structType
            Optional.ofNullable(inputUserAddress.getStructType()).ifPresent(existUserAddressInDB::setStructType);
        }

        Optional.ofNullable(buildAdminList(inputUserAddress, existUserAddressInDB, saveScene)).ifPresent(existUserAddressInDB::setAdminList);
        Optional.ofNullable(buildExtraInfo(request, existUserAddressInDB, userAddressBo)).ifPresent(existUserAddressInDB::setExtra);

        // 检查internation字段
        checkAndLogInternational(inputUserAddress, userAddressBo);

        // 恢复 id, userId
        existUserAddressInDB.setId(id);
        existUserAddressInDB.setUserId(userId);

        existUserAddressInDB.setAddressSnapshotCode(idGeneratorHelper.generateId());

        // byRegion需要做的特殊加密处理，HK SA默认空实现
        IUserAddressRegionHandler userAddressRegionHandler = userAddressRegionHandlerFactory.getHandler(ApiContextHelper.getCommonParam().getRegion());
        userAddressRegionHandler.encryptDetailsV2(existUserAddressInDB, userAddressBo);
        return existUserAddressInDB;
    }

    private void saveCheck(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, int operateType, Long shopId, String userLatitude, String userLongitude,
                           Integer orderSource, Integer checkDistanceFlag, Map<String, Object> extraInfos) {
        //地址条数限制
        Boolean countLimitSwitch = LionKeyEnum.USER_ADDRESS_COUNT_LIMIT_SWITCH.getBooleanValue();
        if (countLimitSwitch && GraySwitchConfig.USER_ADDRESS_COUNT_LIMIT_GRAY_SWITCH.canShowNewBizEntry(userAddressBo.getUserId())) {
            List<UserAddress> userAddressInDBs = userAddressDao.getByUserId(userAddressBo.getUserId());
            Integer countLimit = LionKeyEnum.USER_ADDRESS_COUNT_LIMIT.getIntegerValue();
            if (operateType == AddressOperateType.SAVE.getOperateType() && userAddressInDBs.size() >= countLimit) {
                CatUtils.logCount(CatConstant.TYPE_ADDRESS_COUNT_OUT_LIMIT, ApiContextHelper.getCommonParam().getRegion());
                throw BizException.of(TRespCodeEnum.ADDRESS_OUT_COUNT_LIMIT, I18nClientHolder.basicClient.getText(TRespCodeEnum.ADDRESS_OUT_COUNT_LIMIT.getMsgI18nKey()));
            }
        }

        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        String region = commonParam.getRegion();

        if (shopId != null && shopId > 0) {
            List<UserAddressBo> userAddresses = new ArrayList<>();
            UserAddressBo tmpUserAddressBo = new UserAddressBo();
            tmpUserAddressBo.setAddressId(userAddressBo.getAddressId() == null ? Instant.now().toEpochMilli() : userAddressBo.getAddressId());
            tmpUserAddressBo.setLatitude(userAddressBo.getLatitude());
            tmpUserAddressBo.setLongitude(userAddressBo.getLongitude());
            userAddresses.add(tmpUserAddressBo);
            Integer commonParamCityId = StringUtils.isNotBlank(commonParam.getCityId()) ? Integer.parseInt(commonParam.getCityId()) : null;
            Set<Long> outOfDeliveryAreaAddressIds = lbsRemoteService.filterOutOfDeliveryAreaLocation(shopId, userAddresses, userLatitude, userLongitude, orderSource, commonParamCityId, commonParam.getRegion(), null);
            if (CollectionUtils.isNotEmpty(outOfDeliveryAreaAddressIds)) {
                throw BizException.of(TRespCodeEnum.OUT_OF_DELIVERY_AREA, "");
            }
        }


        Map<String, String> contentMap = new HashMap<>();
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getName())) {
            contentMap.put(CommonConstant.CONTACT_NAME, userAddressBo.getName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getAddressName())) {
            contentMap.put(CommonConstant.ADDRESS_NAME, userAddressBo.getAddressName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getUnitNumber())) {
            contentMap.put(CommonConstant.UNIT_NUMBER, userAddressBo.getUnitNumber());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getBuildingNumber())) {
            contentMap.put(CommonConstant.BUILDING_NUMBER, userAddressBo.getBuildingNumber());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getCustomLabelName())) {
            contentMap.put(CommonConstant.CUSTOM_LABEL_NAME, userAddressBo.getCustomLabelName());
        }
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getAddressDetail())) {
            contentMap.put(CommonConstant.ADDRESS_DETAIL, userAddressBo.getAddressDetail());
        }

        List<String> extraSecurityFields = LionUtils.getListValue(LionKeyEnum.EXTRA_SECURITY_FIELDS.getKey());
        if (org.springframework.util.StringUtils.hasText(userAddressBo.getExtra())) {
            if (CollectionUtils.isNotEmpty(extraSecurityFields)) {
                for (String field : extraSecurityFields) {
                    Object remark = extraInfos.get(field);
                    if (Objects.nonNull(remark) && org.springframework.util.StringUtils.hasText(remark.toString())) {
                        contentMap.put(field, remark.toString());
                    }
                }
            }
        }

        Map<String, Boolean> checkResultMap = contentSecurityRemoteService.contentSecurity(userAddressBo.getUserId(), region, contentMap);

        boolean extraSecurityFieldsRes = false;
        if (CollectionUtils.isNotEmpty(extraSecurityFields)) {
            for (String field : extraSecurityFields) {
                extraSecurityFieldsRes |= Objects.equals(Boolean.TRUE, checkResultMap.get(field));
            }
        }

        if (Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.CONTACT_NAME))
                || Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.ADDRESS_NAME))
                || Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.UNIT_NUMBER))
                || Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.BUILDING_NUMBER))
                || Objects.equals(Boolean.TRUE, checkResultMap.get(CommonConstant.ADDRESS_DETAIL))
                || extraSecurityFieldsRes
        ) {
            throw BizException.of(TRespCodeEnum.HAS_BAD_WORDS, I18nClientHolder.basicClient.getText(I18nEnum.INPUT_CONTENT_HAS_BAD_WORDS.getKey()));
        }

        //poi选点地址校验距离
        if (checkPoiByStructType(userAddressBo) && supportCheckPoiDistance(saveUserAddressBo, checkDistanceFlag)) {
            SailorCommonResponse<SailorCLbsSearchFirstAddressView> sailorCommonResponse = null;
            try {
                sailorCommonResponse = lbsRemoteService.verifyAddress(userAddressBo, region);
            } catch (Exception e) {
                //rpc异常降级为不校验距离
                log.error("verifyAddress 接口异常，地址反查降级，userAddressBo:{}", JSON.toJSONString(userAddressBo), e);
            }
            if (sailorCommonResponse != null && sailorCommonResponse.getCode() == 0 && sailorCommonResponse.getData() != null &&
                    sailorCommonResponse.getData().getPoi() != null) {
                SailorCLbsSearchFirstAddressView searchAddress = sailorCommonResponse.getData();
                //只校验返回数据150-1000米距离的地址
                if (searchAddress.getDirectDistance() >= LionKeyEnum.USER_ADDRESS_CHECK_DISTANCE_MIN_CONFIG.getIntegerValue()
                        && searchAddress.getDirectDistance() <= LionKeyEnum.USER_ADDRESS_CHECK_DISTANCE_MAX_CONFIG.getIntegerValue()) {
                    //打点
                    CatUtils.logCount(CatConstant.ACCORD_WITH_CHECK_DISTANCE_CHECK, region);
                    SailorCLbsAddressSearchPois poi = searchAddress.getPoi();
                    SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressResponse = new SaveOrUpdateUserAddressResponse();
                    saveOrUpdateUserAddressResponse.setCheckDistancePoiDto(UserAddressCheckDistanceConverter.INSTANCE.boToDto(poi));
                    //命中灰度
                    if (GraySwitchConfig.USER_ADDRESS_STRUCT_V3_CHECK_DISTANCE_GRAY_SWITCH.canShowNewBizEntry(userAddressBo.getUserId())) {
                        buildStructAddress(saveOrUpdateUserAddressResponse.getCheckDistancePoiDto(), lbsRemoteService.getGeoAddress(poi, region));
                    }
                    saveOrUpdateUserAddressResponse.setPopTitle(I18nClientHolder.basicClient.getText(I18nEnum.ADDRESS_CHECK_POP_TITLE.getKey()));
                    int distance = searchAddress.getDirectDistance();
                    Map<String, Object> params = Maps.newHashMap();
                    params.put("distance", distance);
                    saveOrUpdateUserAddressResponse.setRecognizePrompt(I18nClientHolder.basicClient.getText(I18nEnum.ADDRESS_CHECK_RECOGNIZE_PROMPT.getKey(), new TemplateParams.Builder().with(params).build()));
                    throw BizException.of(TRespCodeEnum.ADDRESS_CHECK_DISTANCE, "", saveOrUpdateUserAddressResponse);
                }
            }
        }
    }

    private void imgRiskCheck(SaveOrUpdateUserAddressResponse response, Long userId, ApiCommonParam commonParam, UserAddressBo userAddressBo) {
        imgRiskCheck(response, userId, commonParam, userAddressBo, "");
    }

    public void imgRiskCheck(SaveOrUpdateUserAddressResponse response, Long userId, ApiCommonParam commonParam, UserAddressBo userAddressBo, String addressSnapshotCode) {
        if (configClient.isDegradeForImgLabel()) {
            return;
        }
        try {
            ThreadPoolConstant.AUDIT_IMG_EXECUTOR_POOL.execute(() ->
                    addressRiskControlProducer.sendMessage(response, userId, commonParam, userAddressBo.getImgs(), addressSnapshotCode));
        } catch (Exception e) {
            log.error("#UserAddressServiceImpl.imgRiskCheck# except", e);
        }
    }

    private List<ImgItem> buildExtraImg(UserAddressBo userAddressBo, UserAddress userAddressInDB) {
        List<String> imgs = userAddressBo.getImgs();
        if (CollectionUtils.isEmpty(imgs)) {
            return Collections.emptyList();
        }
        Map<String, Integer> imgUrl2Status = new HashMap<>();
        if (userAddressInDB != null) {
            AddressExtra labelImgExtra = Optional.ofNullable(Jsons.parse(userAddressInDB.getExtra(), AddressExtra.class)).orElse(new AddressExtra());
            // 当前数据库中地址的图片信息
            List<ImgItem> currentImgs = CollectionUtils.isNotEmpty(labelImgExtra.getImgs()) ? labelImgExtra.getImgs() : Lists.newArrayList();
            currentImgs = currentImgs.stream().filter(x -> Objects.nonNull(x.getStatus()) && Objects.nonNull(x.getUrl())).collect(Collectors.toList());
            imgUrl2Status = currentImgs.stream().collect(Collectors.toMap(ImgItem::getUrl, ImgItem::getStatus, (x, y) -> x));
        }
        List<ImgItem> updateImgItems = new ArrayList<>(imgs.size());
        for (String img : imgs) {
            ImgItem imgItem = new ImgItem();
            // 如果DB存在该图片，就用该图片的审核信息，否则为待审核状态
            int status = imgUrl2Status.getOrDefault(img, ImgStatusEnum.WAITING_AUDIT.getCode());
            imgItem.setStatus(status);
            imgItem.setUrl(img);
            updateImgItems.add(imgItem);
        }
        return updateImgItems;
    }

    private boolean supportCheckPoiDistance(SaveUserAddressBo saveUserAddressBo, Integer checkDistanceFlag) {
        UserAddressBo userAddressBo = saveUserAddressBo.getUserAddressBo();
        SaveOrUpdateUserAddressRequest request = saveUserAddressBo.getSaveOrUpdateUserAddressRequest();
        //功能开关
        if (!LionKeyEnum.USER_ADDRESS_CHECK_DISTANCE_SWITCH.getBooleanValue()) {
            return false;
        }
        //灰度控制
        if (!GraySwitchConfig.USER_ADDRESS_CHECK_DISTANCE_GRAY_SWITCH.canShowNewBizEntry(userAddressBo.getUserId())) {
            return false;
        }
        //版本控制
        int num = VersionUtil.compareVersion(ApiContextHelper.getCommonParam().getAppVersion(), userAddressCheckDistanceVersion);
        if (num < 0) {
            return false;
        }
        //只对poi选点方式校验
        if (userAddressBo.getAddressSource() == null || userAddressBo.getAddressSource() == 2) {
            return false;
        }
        //新版本前端标识控制
        if (checkDistanceFlag == null || checkDistanceFlag == 0) {
            return false;
        }
        // checkDistanceFlag 在HK等同于 mansionChange，前端传入表明用户是否修改了大厦名
        CatUtils.catMetric("checkDistanceFlag count", String.valueOf(userAddressBo.getUserId()), 1, userAddressBo.getRegion());
        //新逻辑需要校验mansionChange
        if (!GraySwitchConfig.USER_ADDRESS_STRUCT_V3_CHECK_DISTANCE_GRAY_SWITCH.canShowNewBizEntry(userAddressBo.getUserId())) {
            //需要输入大厦名称
            if (StringUtils.isEmpty(userAddressBo.getAddressName())) {
                return false;
            }
        } else {
            //需要输入大厦名称(旧版本mansionChange没有值)
            if (ObjectUtils.isEmpty(request.getMansionChange()) && StringUtils.isEmpty(userAddressBo.getAddressName())) {
                return false;
            }
            //新版本大厦名称用户修改过且不为空需要教研，否则跳过
            if (ObjectUtils.isNotEmpty(request.getMansionChange())) {
                //地址没有变化不需要校验
                if (!request.getMansionChange()) {
                    return false;
                }
                CatUtils.catMetric("mansionChange count", String.valueOf(userAddressBo.getUserId()), 1, userAddressBo.getRegion());
                //地址变化但是清空了大厦名称
                if (request.getMansionChange() && StringUtils.isEmpty(userAddressBo.getAddressName())) {
                    return false;
                }
            }
        }

        return true;
    }

    private void assembleCityInfo(UserAddress userAddress) {
        if (StringUtils.isNotBlank(userAddress.getAdminList())) {
            return;
        }
        if (!org.springframework.util.StringUtils.hasText(userAddress.getLatitude())
                || !org.springframework.util.StringUtils.hasText(userAddress.getLongitude())) {
            return;
        }

        SailorCityView sailorCityView = lbsRemoteService.queryCityInfo(userAddress.getLatitude(), userAddress.getLongitude());
        if (sailorCityView == null) {
            return;
        }
        List<AddressAdmin> addressAdminList = new ArrayList<>();
        AddressAdmin provinceAdmin = new AddressAdmin();
        provinceAdmin.setName(String.valueOf(sailorCityView.getProvinceId()));
        provinceAdmin.setLevel(1);
        addressAdminList.add(provinceAdmin);
        AddressAdmin cityAdmin = new AddressAdmin();
        cityAdmin.setName(String.valueOf(sailorCityView.getCityId()));
        cityAdmin.setLevel(2);
        addressAdminList.add(cityAdmin);
        AddressAdmin districtAdmin = new AddressAdmin();
        districtAdmin.setName(String.valueOf(sailorCityView.getDistrictId()));
        districtAdmin.setLevel(3);
        addressAdminList.add(districtAdmin);
        userAddress.setAdminList(Jsons.writeToString(addressAdminList));
    }

    private Integer getCityId(UserAddress userAddress) {
        List<AddressAdmin> addressAdmins = Jsons.parseArray(userAddress.getAdminList(), AddressAdmin.class);
        Integer cityId = addressAdmins.stream()
                .filter(x -> x.getLevel() == 2)
                .map(y -> Integer.parseInt(y.getName()))
                .findFirst()
                .orElse(null);
        if (cityId == null) {
            log.warn("#UserAddressServiceImpl.getCityId# cityId is null, userAddressBo={}", userAddress);
//            throw BizException.of(TRespCodeEnum.SYS_EXCEPTION, "");
        }
        return cityId;
    }

    @Override
    public void deleteUserAddress(Long addressId, Long userId) {
        if (addressId == null) {
            userAddressDao.setAllAddressInvalid(userId);
            return;
        }
        UserAddress userAddressInDB = userAddressDao.getByIdAndUserId(addressId, userId);
        if (userAddressInDB == null) {
            return;
        }
        userAddressDao.setAddressInvalid(addressId);
    }

    @Override
    public UserAddressBo getUserAddress(long addressId, long userId) throws GeneralSecurityException {
        UserAddress userAddressInDB = userAddressDao.getByIdAndUserId(addressId, userId);
        return ConverterHelper.convertPo2BoV2(userAddressInDB, null);
    }

    @Override
    public List<UserAddressBo> getAllAddressInUser(Long userId, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource) {
        if (userId == null || userId <= 0) {
            return Collections.EMPTY_LIST;
        }
        List<UserAddress> userAddressInDBs = userAddressDao.getByUserId(userId);
        if (CollectionUtils.isEmpty(userAddressInDBs)) {
            return Collections.EMPTY_LIST;
        }
        //地址管理页 只按时间排序即可
        if (scene == GetAllAddressInUserScene_Address_Manager) {
            // 非当前region的地址沉底
            return userAddressInDBs.stream().map(x -> ConverterHelper.convertPo2Bo(x, configClient.getLabelType2Icon(), configClient.getBlackImgUrls()))
                    .sorted(Comparator.comparing(UserAddressBo::getRegion, Comparator.comparing(region -> region.equals(ApiContextHelper.getCommonParam().getRegion())))
                            .thenComparing(UserAddressBo::getCtime).reversed())
                    .collect(Collectors.toList());
        } else if (scene == GetAllAddressInUserScene_Submit_Page || scene == GetAllAddressInUserScene_First_Page) {
            // 首页送达地址浮层 和 提单页时 排序逻辑较为复杂：
            // 配送范围内的展示在上面 配送范围外的展示在下面且置灰
            // 配送范围内排序：离定位远近（1KM内）> 地址对应的最近使用/编辑时间
            // 配送范围外排序：地址添加时间倒序排序
            List<UserAddressBo> userAddressBos = userAddressInDBs.stream().map(x -> ConverterHelper.convertPo2Bo(x, configClient.getLabelType2Icon(), configClient.getBlackImgUrls())).collect(Collectors.toList());

            ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
            Integer cityId = StringUtils.isNotBlank(commonParam.getCityId()) ? Integer.parseInt(commonParam.getCityId()) : null;

            Set<Long> outOfDeliveryAreaLocationAddressIds;
            // 不在配送范围列表
            // 批量过滤超出配送范围的地址
            outOfDeliveryAreaLocationAddressIds = lbsRemoteService.batchFilterOutOfDeliveryAddresses(shopId, userAddressBos, userLatitude, userLongitude, orderSource, cityId, commonParam.getRegion());

            // 不在服务范围列表
            List<Long> outOf2 = scmRemoteService.addressOutOfServiceBatch(userAddressBos, cityId, commonParam.getRegion(), userLatitude, userLongitude);

            boolean needJudgeInService = false;
            if (CollectionUtils.isNotEmpty(outOf2)) {
                log.info("user address querySubmit out of service:{}", outOf2);
                CatUtils.logCount("address_not_in_service_count_query_submit", CollectionUtils.size(outOf2), commonParam.getRegion());
                if (FlowUtil.judgeGrayByLion(String.valueOf(userId), "address_fence_gray")) {
                    needJudgeInService = true;
                }
            }

            boolean finalNeedJudgeInService = needJudgeInService;
            List<UserAddressBo> outOfDeliveryAreaLocationAddress = userAddressBos.stream()
                    .filter(x -> {
                        if (outOfDeliveryAreaLocationAddressIds.contains(x.getAddressId())) {
                            return true;
                        } else if (finalNeedJudgeInService) {
                            return outOf2.contains(x.getAddressId());
                        } else {
                            return false;
                        }
                    })
                    .sorted(Comparator.comparingLong(UserAddressBo::getCtime).reversed())
                    .collect(Collectors.toList());

            List<UserAddressBo> inDeliveryAreaLocationAddress = userAddressBos.stream()
                    .filter(x -> !outOfDeliveryAreaLocationAddressIds.contains(x.getAddressId()))
                    .filter(x -> {
                        if (finalNeedJudgeInService) {
                            return !outOf2.contains(x.getAddressId());
                        } else {
                            return true;
                        }
                    })
                    .collect(Collectors.toList());

            List<UserAddressBo> inDistanceAddress;
            if (userLatitude != null && userLongitude != null) {
                inDistanceAddress = filterAddressListWithinDistance(inDeliveryAreaLocationAddress, 1000,
                        Double.valueOf(userLatitude), Double.valueOf(userLongitude));
            } else {
                inDistanceAddress = new ArrayList<>();
            }
            List<Long> inDistanceAddressIds = inDistanceAddress.stream().map(UserAddressBo::getAddressId).collect(Collectors.toList());
            List<UserAddressBo> outOfDistanceAddress = inDeliveryAreaLocationAddress.stream()
                    .filter(x -> !inDistanceAddressIds.contains(x.getAddressId()))
                    .sorted(Comparator.comparingLong(UserAddressBo::getLatestTime).reversed())
                    .collect(Collectors.toList());

            List<UserAddressBo> result = new ArrayList<>();
            result.addAll(inDistanceAddress);
            result.addAll(outOfDistanceAddress);
            if (configClient.isPopUpSortDegradeSwitch()) {
                // 不在配送范围，且不同region
                List<UserAddressBo> outOfDistanceAddressNotSameRegion = outOfDeliveryAreaLocationAddress.stream()
                        .filter(x -> !x.getRegion().equals(commonParam.getRegion()))
                        .collect(Collectors.toList());
                List<UserAddressBo> outOfDistanceAddressSameRegion = ListUtils.removeAll(outOfDeliveryAreaLocationAddress, outOfDistanceAddressNotSameRegion);
                result.addAll(outOfDistanceAddressSameRegion);
                result.addAll(outOfDistanceAddressNotSameRegion);
            } else {
                result.addAll(outOfDeliveryAreaLocationAddress);
                Collections.sort(result, (x1, x2) -> {
                    boolean regionFlag1 = x1.getRegion().equals(commonParam.getRegion());
                    boolean regionFlag2 = x2.getRegion().equals(commonParam.getRegion());
                    if (regionFlag1 && !regionFlag2) {
                        return -1;
                    } else if (!regionFlag1 && regionFlag2) {
                        return 1;
                    } else {
                        return 0;
                    }
                });
            }

            List<Long> outAll = Lists.newArrayList();
            outAll.addAll(outOfDeliveryAreaLocationAddressIds);
            if (needJudgeInService) {
                outAll.addAll(outOf2);
            }
            result.stream().forEach(userAddressBo -> userAddressBo.setDeliveryStatus(outAll.contains(userAddressBo.getAddressId()) ? 1 : 0));
            return result;
        }
        return Collections.EMPTY_LIST;
    }

    @Override
    public List<UserAddressBo> getAllAddressInUserV2(Long userId, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource, String bizLine, Long poiId, Integer labelIconVersion) throws TException {
        boolean validateParamGetAllAddressInUserV2 = validateParamGetAllAddressInUserV2(userId, scene, validScenes, bizLine);
        if (!validateParamGetAllAddressInUserV2) {
            throw BizException.of(TRespCodeEnum.PARAM_ERROR, "param invalid");
        }

        CatUtils.reportGetAllAddressInUserV2("get_all_address_V2", String.valueOf(scene), bizLine);

        List<UserAddress> userAddressInDBs = userAddressDao.getByUserId(userId);
        if (CollectionUtils.isEmpty(userAddressInDBs)) {
            return Collections.emptyList();
        }

        IUserAddressBizLineHandler IUserAddressBizLineHandler = userAddressBizLineHandlerFactory.getService(bizLine);
        return IUserAddressBizLineHandler.specificSortUserAddress(userAddressInDBs, scene, shopId, userLatitude, userLongitude, orderSource, poiId, labelIconVersion);
    }

    public static boolean validateParamGetAllAddressInUserV2(Long userId, Integer scene, Set<Integer> validScenes, String bizLine) {
        // 校验 userId, 首页未登录直接返回空不做校验
        if (!Objects.equals(scene, GetAllAddressInUserScene_First_Page)) {
            if (userId == null || userId <= 0) {
                log.info("getAllAddressInUserV2 userId error, userId:{}", userId);
                String region = ApiContextHelper.getCommonParam() != null ? ApiContextHelper.getCommonParam().getRegion() : "";
                userId = userId == null ? 0L : userId;
                CatUtils.catMetric("invalid_user", String.valueOf(userId), 1, region);
                return false;
            }
        }

        // 校验 scene
        if (!validScenes.contains(scene)) {
            log.info("Illegal scene, scene:{}", scene);
            String region = ApiContextHelper.getCommonParam() != null ? ApiContextHelper.getCommonParam().getRegion() : "";
            scene = scene == null ? -1 : scene;
            CatUtils.catMetric("invalid_scene", String.valueOf(scene), 1, region);
            return false;
        }

        // 校验region
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        String region = commonParam.getRegion();
        if (StringUtils.isBlank(region)) {
            return false;
        }

        // 补充业务线校验
        checkArgument(Objects.nonNull(bizLine), "bizLine is null");
        if (!bizLine.equals(BizLineEnum.KFOOD.getCode()) && !bizLine.equals(BizLineEnum.KEEMART.getCode())){
            throw new IllegalArgumentException("Invalid bizLine: " + bizLine);
        }

        // 所有参数都有效
        return true;
    }

    @Override
    public GetAddressPopUpDataResponse getAddressPopUpData(Integer scene, String userLatitude, String userLongitude, Boolean clientLastChoose, Integer labelIconVersion) throws TException {
        Long userId = ApiContextHelper.getCommonParam().getUserId();
        GetAddressPopUpDataResponse response = new GetAddressPopUpDataResponse();
        List<AddressPopUpChoice> choices = new ArrayList<>();
        choices.add(new AddressPopUpChoice(2, I18nClientHolder.basicClient.getText(I18nEnum.USE_OTHER_POI.getKey())));
        response.setChoices(choices);
        //什么场景下获取弹窗 1.首次登录/注册后进入 2.用户定位POI超出服务范围 3.正常场景打开app 4.用户点击地址栏
        //对应prd说明： https://km.sankuai.com/collabpage/1478268084#id-4.3%20%E5%9C%B0%E5%9D%80%E7%AE%A1%E7%90%86
        if (scene == AddressPopUpDataScene.FIRST_LOGIN.getSceneId()) {
            response.setTitle(I18nClientHolder.basicClient.getText(I18nEnum.WELCOME_TITLE.getKey()));
            response.setSubTitle(I18nClientHolder.basicClient.getText(I18nEnum.WELCOME_SUB_TITLE.getKey()));
            response.getChoices().add(new AddressPopUpChoice(1, I18nClientHolder.basicClient.getText(I18nEnum.USE_CURRENT_POI.getKey())));
            return response;
        } else if (scene == AddressPopUpDataScene.OUT_OF_SERVICE.getSceneId()) {
            response.setTitle("");
            response.setSubTitle(I18nClientHolder.basicClient.getText(I18nEnum.OUT_OF_AREA_SUB_TITLE.getKey()));
            PopUpAddressDTO allAddressInUserForPopUp = getAllAddressInUserForPopUp(userId, GetAllAddressInUserScene_First_Page, null, userLatitude, userLongitude, null, labelIconVersion);
            List<UserAddressDto> addressDtos = allAddressInUserForPopUp.getPopUpAddressDtos();
            response.setAddressDtos(addressDtos);
            return response;
        } else if (scene == AddressPopUpDataScene.NORMAL.getSceneId()) {
            response.getChoices().add(new AddressPopUpChoice(1, I18nClientHolder.basicClient.getText(I18nEnum.USE_CURRENT_POI.getKey())));
            PopUpAddressDTO allAddressInUserForPopUp = getAllAddressInUserForPopUp(userId, GetAllAddressInUserScene_First_Page, null, userLatitude, userLongitude, null, labelIconVersion);
            List<UserAddressDto> addressDtos = allAddressInUserForPopUp.getPopUpAddressDtos();
            if (CollectionUtils.isEmpty(addressDtos) && !clientLastChoose) {
                response.setTitle(I18nClientHolder.basicClient.getText(I18nEnum.WELCOME_TITLE2.getKey()));
            } else {
                response.setTitle(I18nClientHolder.basicClient.getText(I18nEnum.WELCOME_BACK_TITLE.getKey()));
                response.setSubTitle(I18nClientHolder.basicClient.getText(I18nEnum.WELCOME_BACK_SUB_TITLE.getKey()));
                response.setAddressDtos(addressDtos);
            }
            return response;
        } else if (scene == AddressPopUpDataScene.CLICK_ADDRESS.getSceneId()) {
            response.getChoices().add(new AddressPopUpChoice(1, I18nClientHolder.basicClient.getText(I18nEnum.USE_CURRENT_POI.getKey())));
            response.setTitle(I18nClientHolder.basicClient.getText(I18nEnum.MAKE_SURE_TITLE.getKey()));
            PopUpAddressDTO allAddressInUserForPopUp = getAllAddressInUserForPopUp(userId, GetAllAddressInUserScene_First_Page, null, userLatitude, userLongitude, null, labelIconVersion);
            List<UserAddressDto> addressDtos = allAddressInUserForPopUp.getPopUpAddressDtos();
            response.setAddressDtos(addressDtos);
            return response;
        }
        return response;
    }


    public static void validateParamAddressPopUpData2(String userLatitude, String userLongitude) {
        if (StringUtils.isBlank(userLatitude) || StringUtils.isBlank(userLongitude)) {
            throw BizException.of(TRespCodeEnum.PARAM_ERROR, I18nClientHolder.basicClient.getText(TRespCodeEnum.PARAM_ERROR.getMsgI18nKey()));
        }
    }

    @Override
    public GetAddressPopUpDataResponse getAddressPopUpData2(Integer scene, String userLatitude, String userLongitude, Boolean clientLastChoose, Boolean openLocation, boolean newStyle, Integer labelIconVersion) throws TException {
        validateParamAddressPopUpData2(userLatitude, userLongitude);
        Long userId = Objects.isNull(ApiContextHelper.getCommonParam()) ? 0 : ApiContextHelper.getCommonParam().getUserId();
        GetAddressPopUpDataResponse response = new GetAddressPopUpDataResponse();
        List<AddressPopUpChoice> choices = new ArrayList<>();
        Integer countLimit = LionKeyEnum.USER_ADDRESS_COUNT_LIMIT.getIntegerValue();
        if (Objects.equals(Boolean.TRUE, openLocation)) {
            // 开启定位
            choices.add(new AddressPopUpChoice(1, i18nClientService.getI18nValue(newStyle ? I18nEnum.RELOCATE.getKey() : I18nEnum.USE_CURRENT_POI.getKey())));
        } else {
            // 未开启定位
            choices.add(new AddressPopUpChoice(1, i18nClientService.getI18nValue(newStyle ? I18nEnum.RELOCATE.getKey() : I18nEnum.ENABLE_CURRENT_POI.getKey())));
        }
        response.setChoices(choices);
        response.setShowPopUp2Style(newStyle);

        CatUtils.reportPopUpDataV2("get_address_pop_up_data_2", scene);
        //什么场景下获取弹窗 1.首次登录/注册后进入 2.已废弃 3.正常场景打开app 4.用户点击地址栏 5.超区
        if (Objects.equals(scene, AddressPopUpDataScene.FIRST_LOGIN.getSceneId())) {
            response.setTitle(i18nClientService.getI18nValue(I18nEnum.WELCOME_TITLE.getKey()));
            response.setSubTitle(i18nClientService.getI18nValue(I18nEnum.CONFIRM_NEARBY_RESTAURANT.getKey()));
            return response;
        } else if (Objects.equals(scene, AddressPopUpDataScene.NORMAL.getSceneId())) {
            PopUpAddressDTO allAddressInUserForPopUp = getAllAddressInUserForPopUp(userId, GetAllAddressInUserScene_First_Page, null, userLatitude, userLongitude, null, labelIconVersion);
            if (!clientLastChoose) {
                response.setTitle(newStyle ? "" : i18nClientService.getI18nValue(I18nEnum.CONFIRM_LOCATION.getKey()));
            } else {
                response.setTitle(i18nClientService.getI18nValue(I18nEnum.WELCOME_BACK_TITLE.getKey()));
                response.setSubTitle(i18nClientService.getI18nValue(I18nEnum.WELCOME_BACK_SUB_TITLE.getKey()));
            }
            response.setAddressDtos(allAddressInUserForPopUp.getPopUpAddressDtos());
            response.setUpperLimit(allAddressInUserForPopUp.getUserAddressCnt() >= countLimit);
            return response;
        } else if (Objects.equals(scene, AddressPopUpDataScene.CLICK_ADDRESS.getSceneId())) {
            response.setTitle(newStyle ? "" : i18nClientService.getI18nValue(I18nEnum.CONFIRM_LOCATION.getKey()));
            PopUpAddressDTO allAddressInUserForPopUp = getAllAddressInUserForPopUp(userId, GetAllAddressInUserScene_First_Page, null, userLatitude, userLongitude, null, labelIconVersion);
            response.setAddressDtos(allAddressInUserForPopUp.getPopUpAddressDtos());
            response.setUpperLimit(allAddressInUserForPopUp.getUserAddressCnt() >= countLimit);
            return response;
        } else if (Objects.equals(scene, AddressPopUpDataScene.OUT_AREA.getSceneId())) {
            response.setTitle(newStyle ? "" : i18nClientService.getI18nValue(I18nEnum.CONFIRM_LOCATION.getKey()));
            PopUpAddressDTO allAddressInUserForPopUp = getAllAddressInUserForPopUp(userId, GetAllAddressInUserScene_First_Page, null, userLatitude, userLongitude, null, labelIconVersion);
            response.setAddressDtos(allAddressInUserForPopUp.getPopUpAddressDtos());
            response.setUpperLimit(allAddressInUserForPopUp.getUserAddressCnt() >= countLimit);
            return response;
        }
        return response;
    }

    //地址弹窗里 需要对地址名去重 同时限制最多返回5个
    // see more details in page 3.2 of 24/11/29 https://km.sankuai.com/collabpage/2595535410
    private PopUpAddressDTO getAllAddressInUserForPopUp(Long userId, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource, Integer labelIconVersion) throws TException {
        List<UserAddressBo> addressDtos = getAllAddressInUserV2(userId, scene, shopId, userLatitude, userLongitude, orderSource,BizLineEnum.KFOOD.getCode(),null, labelIconVersion);

        // 版控 >=2.1.400
        boolean matchVersion = VersionUtil.compareVersion(ApiContextHelper.getCommonParam().getAppVersion(), configClient.getExpPopUpV2AppVersion()) >= 0;

        Predicate<UserAddressBo> filterPredicate = userAddressBo -> true;
        if (matchVersion && configClient.presentAllAddress) {
            // 不需要去重，保留所有地址
            filterPredicate = userAddressBo -> true;
        } else if (matchVersion && configClient.regionsOfHKSA.contains(ApiContextHelper.getCommonParam().getRegion())) {
            // HK 地区按 addressName 去重
            filterPredicate = StreamUtil.distinctByKeyIgnoreEmptyStr(UserAddressBo::getAddressName);
        } else if (matchVersion && configClient.regionsOfGccMega.contains(ApiContextHelper.getCommonParam().getRegion())) {
            // GCC 地区按 buildingName 去重
            filterPredicate = StreamUtil.distinctByKeyIgnoreEmptyStr(userAddressBo -> {
                try {
                    UserAddressDetailsV2 detailsV2 = UserAddressDetailsV2.fromJson(userAddressBo.getDetailsV2());
                    String buildingName = detailsV2.getField(BUILDING_NAME);
                    // 对于没有buildingName的区域，将其转换为空字符串，不去重
                    return buildingName != null ? buildingName : "";
                } catch (Exception e) {
                    log.warn("Failed to parse detailsV2 for buildingName: {}", e.getMessage());
                    return "";
                }
            });
        }


        List<UserAddressDto> popUpAddressDtos = addressDtos.stream()
                .filter(filterPredicate)
                .map(UserAddressConverter.INSTANCE::bo2Dto)
                .limit(configClient.getPopUpAddressNumLimit())
                .collect(Collectors.toList());

        PopUpAddressDTO result = new PopUpAddressDTO();
        result.setPopUpAddressDtos(popUpAddressDtos);
        result.setUserAddressCnt(addressDtos.size());
        return result;
    }


    @Override
    public UserAddressBo getUserAddressInDistance(String latitude, String longitude) {
        Long userId = ApiContextHelper.getCommonParam().getUserId();
        List<UserAddress> userAddressInDBs = userAddressDao.getByUserId(userId);
        if (CollectionUtils.isEmpty(userAddressInDBs)) {
            return null;
        }
        List<UserAddressBo> userAddressBos = userAddressInDBs.stream().map(x -> ConverterHelper.convertPo2Bo(x, configClient.getLabelType2Icon(), configClient.getBlackImgUrls())).collect(Collectors.toList());
        List<UserAddressBo> inDistance = filterAddressListWithinDistance(userAddressBos, configClient.firstPageAddressDistance, Double.valueOf(latitude), Double.valueOf(longitude));
        if (CollectionUtils.isNotEmpty(inDistance)) {
            return inDistance.get(0);
        }
        return null;
    }

    @Override
    public GetNearbyShopResponse getNearbyShop(String userLatitude, String userLongitude) {
        GetNearbyShopResponse response = new GetNearbyShopResponse();
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        Integer cityId = StringUtils.isNotBlank(commonParam.getCityId()) ? Integer.valueOf(commonParam.getCityId()) : null;
        String region = commonParam.getRegion();
        boolean inService = lbsRemoteService.judgeUserInService(userLatitude, userLongitude, cityId, region);
        response.setHasShop(inService);
        if (inService || poiNameWhenOutOfService) {
            SailorCLbsAddressSearchPois poiInfo = lbsRemoteService.getPoiInfo(userLatitude, userLongitude);
            //首页地址结构化，premise,streetNumber,street,subDistrict,province
            if (ObjectUtils.isNotEmpty(poiInfo)) {
                response.setAddress(poiInfo == null ? "" : poiInfo.getAddress());
                if (!LionKeyEnum.USER_ADDRESS_HOME_PAGE_STRUCT_SWITCH.getBooleanValue()) {
                    response.setPoiName(poiInfo == null ? "" : poiInfo.getName());
                } else {
                    StringBuilder poiNameStr = new StringBuilder();
                    if (StringUtils.isNotEmpty(poiInfo.getPremise())) {
                        poiNameStr.append(poiInfo.getPremise()).append(",");
                    }
                    if (StringUtils.isNotEmpty(poiInfo.getStreetNumber()) && StringUtils.isNotEmpty(poiInfo.getStreet())) {
                        poiNameStr.append(poiInfo.getStreetNumber()).append(" ").append(poiInfo.getStreet()).append(",");
                    } else {
                        if (StringUtils.isNotEmpty(poiInfo.getStreetNumber())) {
                            poiNameStr.append(poiInfo.getStreetNumber()).append(",");
                        }
                        if (StringUtils.isNotEmpty(poiInfo.getStreet())) {
                            poiNameStr.append(poiInfo.getStreet()).append(",");
                        }
                    }
                    if (StringUtils.isNotEmpty(poiInfo.getSubDistrict())) {
                        poiNameStr.append(poiInfo.getSubDistrict()).append(",");
                    }
                    if (StringUtils.isNotEmpty(poiInfo.getProvince())) {
                        poiNameStr.append(poiInfo.getProvince());
                    }
                    boolean endWithComma = StringUtils.isNotEmpty(poiNameStr.toString()) && poiNameStr.toString().endsWith(",") ? true : false;
                    response.setPoiName(endWithComma ? poiNameStr.deleteCharAt(poiNameStr.length() - 1).toString() : poiNameStr.toString());
                }
            }
            response.setPoiInfo(Jsons.writeToString(poiInfo));
        }
        return response;
    }

    @Override
    public JudgeServiceAreaResponse judgeServiceArea(String userLatitude, String userLongitude) {
        JudgeServiceAreaResponse response = new JudgeServiceAreaResponse();
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        Integer cityId = StringUtils.isNotBlank(commonParam.getCityId()) ? Integer.valueOf(commonParam.getCityId()) : null;
        String region = commonParam.getRegion();
        response.setInServiceArea(lbsRemoteService.judgeUserInService(userLatitude, userLongitude, cityId, region));
        return response;
    }

    @Override
    public UserAddressBo getRecommendAddress(Long userId, Long shopId, String latitude, String longitude, Integer orderSource, Integer cityId, String region) {
        CatUtils.reportRecommendAddress("get_recommend_address");
        List<UserAddress> userAddressInDBs = userAddressDao.getByUserId(userId);
        //用户没有地址
        if (CollectionUtils.isEmpty(userAddressInDBs)) {
            return null;
        }
        List<UserAddressBo> userAddressBos = userAddressInDBs.stream().map(x -> ConverterHelper.convertPo2Bo(x, configClient.getLabelType2Icon(), configClient.getBlackImgUrls())).collect(Collectors.toList());

        Set<Long> outOfDeliveryAreaAddressIds;
        outOfDeliveryAreaAddressIds = lbsRemoteService.batchFilterOutOfDeliveryAddresses(shopId, userAddressBos,
                    latitude, longitude, orderSource, cityId, region);


        List<UserAddressBo> validUserAddress = userAddressBos.stream()
                .filter(x -> !outOfDeliveryAreaAddressIds.contains(x.getAddressId()))
                .collect(Collectors.toList());

        // 检查是否在服务范围
        List<Long> outOf2 = scmRemoteService.addressOutOfServiceBatch(validUserAddress, cityId, region, latitude, longitude);
        if (CollectionUtils.isNotEmpty(outOf2)) {
            log.info("user address query out of service:{}", outOf2);
            CatUtils.logCount("address_not_in_service_count_query", CollectionUtils.size(outOf2), region);
            if (FlowUtil.judgeGrayByLion(String.valueOf(userId), "address_fence_gray")) {
                validUserAddress = validUserAddress.stream()
                        .filter(x -> !outOf2.contains(x.getAddressId()))
                        .collect(Collectors.toList());
            }
        }

        List<UserAddressBo> inDistance = filterAddressListWithinDistance(validUserAddress, recommendAddressDistance, Double.valueOf(latitude), Double.valueOf(longitude));
        if (CollectionUtils.isNotEmpty(inDistance)) {
            return inDistance.get(0);
        } else {
            CatUtils.logCount(CatConstant.TYPE_ADDRESS_NOT_SUIT_RECOMMEND, region);
            throw BizException.of(TRespCodeEnum.ADDRESS_NOT_SUIT_RECOMMEND, "");
        }
    }

    @Override
    public List<NamePhoneItem> getNamePhoneList(long userId) {
        List<UserAddress> userAddressList = userAddressDao.getByUserId(userId);
        if (CollectionUtils.isEmpty(userAddressList)) {
            return new ArrayList<>();
        }
        // 按修改时间降序
        userAddressList.sort(Comparator.comparingLong(UserAddress::getUtime).reversed());
        // 根据手机号去重，并转换为NamePhoneItem列表
        return userAddressList.stream()
                .filter(StreamUtil.distinctByKey(UserAddress::getPhone))
                .limit(3)
                .map(address -> new NamePhoneItem(address.getName(), address.getPhone(), address.getInterCode()))
                .collect(Collectors.toList());
    }

    @Override
    public RelocationAddressResponse compareLbsAndRelocateBestAddr(RelocationAddressRequest request) {
        long userId = ApiContextHelper.getCommonParam().getUserId();
        checkArgument(userId > 0, "");
        //checkArgument(Objects.nonNull(request.getAddressId()), "");
        checkArgument(StringUtils.isNotBlank(request.getUserLatitude())
                && !FRONTEND_LBS_UNDIFINED.equals(request.getUserLatitude()), "");
        checkArgument(StringUtils.isNotBlank(request.getUserLongitude())
                && !FRONTEND_LBS_UNDIFINED.equals(request.getUserLongitude()), "");
        checkArgument(StringUtils.isNotBlank(request.getAddressLatitude()), "");
        checkArgument(StringUtils.isNotBlank(request.getAddressLongitude()), "");

        // compare if these 2 lbs are same.
        double userLatitude = Double.parseDouble(request.getUserLatitude());
        double userLongitude = Double.parseDouble(request.getUserLongitude());
        double addrLatitude = Double.parseDouble(request.getAddressLatitude());
        double addrLongitude = Double.parseDouble(request.getAddressLongitude());

        boolean isSame = RelocateUtil.isSameLbs(userLatitude, userLongitude, addrLatitude, addrLongitude,
                configClient.firstPageAddressDistance);

        // build response and check if they are same.
        RelocationAddressResponse resp = RelocateUtil.buildResp(request);
        if (isSame) { // if same then return directly
            resp.setIsSameAddress(true);
            return resp;
        }// not same lbs, then set i18n reminder text.
        resp.setIsSameAddress(false);
        resp.setRelocationText(i18nClientService.getI18nValue(I18nEnum.HOME_ADDRESS_RELOCATION_REMIND_TITLE.getKey()));

        // ab test 逻辑:  1:新逻辑A类-只提示; 2: 新逻辑B类-提供1km内的可选地址; 3/4: 旧逻辑. 理论上不应该有C/D的逻辑; 详见PRD第四章首页功能2: https://km.sankuai.com/collabpage/2505299063
        // check AB test hit result, if ab != 2 (B choice), then return directly
        if (!RelocateUtil.isABTestNeedSearchBestAddr(request)) {
            return resp;
        }

        // if AB test hit B result, then search the best address within 1 km
        List<UserAddress> addressDOs = userAddressDao.getByUserId(userId);
        if (CollectionUtils.isEmpty(addressDOs)) {
            resp.setExtMsg(String.format("user address list num=0, %s", userId));
            return resp;
        }

        // convert to BO
//        List<UserAddressBo> addressBOs = addressDOs.stream()
//                .map(UserAddressConverter.INSTANCE::po2Bo)
//                .collect(Collectors.toList());

        List<UserAddressBo> addressBOs = addressDOs.stream()
                .map(x -> ConverterHelper.convertPo2Bo(x, configClient.getLabelType2Icon(), configClient.getBlackImgUrls()))
                .collect(Collectors.toList());

        // filter addresses in 1000m nearby area from user lbs.
        List<UserAddressBo> inDistanceAddrBOS = filterAddressListWithinDistance(addressBOs,
                1000, userLatitude, userLongitude);
        if (CollectionUtils.isEmpty(inDistanceAddrBOS)) {
            resp.setExtMsg(String.format("user address list in 1km distance num=%d, u=%s", inDistanceAddrBOS.size(), userId));
            return resp;
        }

        // filter addresses out of service
        Integer cityId = StringUtils.isNotBlank(ApiContextHelper.getCommonParam().getCityId()) ? Integer.parseInt(ApiContextHelper.getCommonParam().getCityId()) : null;
        List<Long> outOf2 = scmRemoteService.addressOutOfServiceBatch(inDistanceAddrBOS,
                cityId, ApiContextHelper.getCommonParam().getRegion(),
                request.getUserLatitude(), request.getUserLongitude());
        List<UserAddressBo> inServiceAndDistanceAddrBOS = inDistanceAddrBOS.stream()
                .filter(x -> !outOf2.contains(x.getAddressId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(inServiceAndDistanceAddrBOS)) {
            resp.setExtMsg(String.format("user address list in 1km distance num=%d, out of LBS service num=%d, u=%s", inDistanceAddrBOS.size(), outOf2.size(), userId));
            return resp;
        }

        resp.setUserAddressDto(UserAddressConverter.INSTANCE.bo2Dto(inServiceAndDistanceAddrBOS.get(0)));
        resp.setRelocationText(i18nClientService.getI18nValue(I18nEnum.HOME_ADDRESS_RELOCATION_REMIND_CHANGEADDR_TITLE.getKey()));

        return resp;
    }

    public static List<UserAddressBo> filterAddressListWithinDistance(List<UserAddressBo> userAddressBos, double diff_distance, double sourceLat1, double sourceLng1) {
        if (CollectionUtils.isEmpty(userAddressBos)) {
            return new ArrayList();
        }
        // 用来粗略计算是否超过距离
        ApproximateGreaterThanDistance approximateGtDistance = new ApproximateGreaterThanDistance(sourceLat1, diff_distance);

        Map<Long, UserAddressBo> id2Addrs = new HashMap<>(userAddressBos.size());
        List<Distance> distanceList = new ArrayList<>(userAddressBos.size());

        for (UserAddressBo wmUserHisAddr : userAddressBos) {
            if (wmUserHisAddr == null) {
                continue;
            }

            double lat2 = Double.valueOf(wmUserHisAddr.getLatitude());
            double lng2 = Double.valueOf(wmUserHisAddr.getLongitude());

            if (approximateGtDistance.isGreaterThanDistance(sourceLat1, sourceLng1, lat2, lng2)) {
                log.info("approximateGtDistance.isGreaterThanDistance addr: {}", wmUserHisAddr);
                continue;
            }

            double dis = LBSUtil.getPolylineDistance(sourceLng1, sourceLat1, lng2, lat2);
            if (dis > diff_distance) {
                continue;
            }

            id2Addrs.put(wmUserHisAddr.getAddressId(), wmUserHisAddr);
            distanceList.add(new Distance(wmUserHisAddr.getAddressId(), dis, wmUserHisAddr.getLatestTime()));
        }

        if (distanceList.isEmpty()) {
            return Collections.emptyList();
        }

        Collections.sort(distanceList);

        List<UserAddressBo> list = new ArrayList<>(distanceList.size());
        for (Distance distance : distanceList) {
            UserAddressBo hisAddr = id2Addrs.get(distance.getId());
            // hisAddr.setDistance(distance.getDistance());
            list.add(hisAddr);
        }

        log.info("距离下单位置指定距离内的门店可配送地址id:{}", distanceList);
        return list;
    }

    public void buildStructAddress(CheckDistancePoiDto checkDistancePoiDto, SailorMapGeoResult geoAddress) {
        if (ObjectUtils.isNotEmpty(geoAddress) && ObjectUtils.isNotEmpty(geoAddress.getPoi())
                && ObjectUtils.isNotEmpty(checkDistancePoiDto)) {
            SailorMapGeoPoi poi = geoAddress.getPoi();
            checkDistancePoiDto.setCity(poi.getCity());
            checkDistancePoiDto.setDistrict(poi.getDistrict());
            checkDistancePoiDto.setStreet(poi.getStreet());
            checkDistancePoiDto.setStreetNumber(poi.getStreetNumber());
            checkDistancePoiDto.setPremise(poi.getPremise());
            checkDistancePoiDto.setSubPremise(poi.getSubPremise());
            checkDistancePoiDto.setSubDistrict(poi.getSubDistrict());
            checkDistancePoiDto.setProvince(poi.getProvince());
        }
    }

    public static class Distance implements Comparable<Distance> {
        private long id;
        private double distance;
        private long latestTime;

        public Distance(long id, double distance, long latestTime) {
            this.id = id;
            this.distance = distance;
            this.latestTime = latestTime;
        }

        public Distance() {
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }

        public long getLatestTime() {
            return latestTime;
        }

        public void setLatestTime(long latestTime) {
            this.latestTime = latestTime;
        }

        @Override
        public int compareTo(Distance o) {
            int distanceCompare = Double.valueOf(this.getDistance()).compareTo(o.getDistance());
            if (distanceCompare != 0) {
                return distanceCompare;
            }
            return -Long.valueOf(this.latestTime).compareTo(o.getLatestTime());
        }

        @Override
        public String toString() {
            return "Distance{" +
                    "id=" + id +
                    ", distance=" + distance +
                    ", latestTime=" + latestTime +
                    '}';
        }
    }

    private boolean checkPoiByStructType(UserAddressBo userAddressBo) {
        if (configClient.isAddressStructDegrade()) {
            return true;
        }
        return userAddressBo.getStructType() == AddressStructTypeEnum.STRUCT_TYPE.getCode();
    }

}
