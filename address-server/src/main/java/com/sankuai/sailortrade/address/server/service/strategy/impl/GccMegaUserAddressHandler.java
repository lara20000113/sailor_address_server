package com.sankuai.sailortrade.address.server.service.strategy.impl;

import com.alibaba.fastjson.JSON;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsSearchFirstAddressView;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCommonResponse;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.client.user.response.SaveOrUpdateUserAddressResponse;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressDetailsV2;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.service.UserAddressSchemaService;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressServiceImpl;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.utils.VersionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.sankuai.sailortrade.address.server.constant.UserAddressSchemaConstant.*;

@Service("GccMegaUserAddressHandler")
@Slf4j
public class GccMegaUserAddressHandler extends DefaultUserAddressRegionHandler {
    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;
    @Autowired
    private UserAddressSchemaService userAddressSchemaService;
    @Autowired
    @Lazy
    private UserAddressServiceImpl userAddressService;
    @Resource
    private LbsRemoteService lbsRemoteService;
    @Autowired
    private ConfigClient configClient;
    @ConfigValue(key = "user_address_check_distance_version_gcc_mega", defaultValue = "3.0.0")
    private String userAddressCheckDistanceVersionGccMega;
    @Override
    public void decryptDetailsV2(List<UserAddressBo> userAddressBos) {
        userAddressBos.forEach(x -> {
            try {
                x.setDetailsV2(addressSensitiveKms.decryptUTF8String(
                        AddressSensitiveKmsConfig.DETAILS_V2_KEY_NAME, x.getDetailsV2Encrypt()));
                x.setCombinedAddressBrief(userAddressSchemaService.formatAddress(UserAddressDetailsV2.fromJson(x.getDetailsV2()), x.getRegion(), structTypeMap.get(x.getStructType()), COMBINED_ADDRESS_BRIEF_TEMPLATE, x.getExtra()));
                x.setCombinedAddressDetail(userAddressSchemaService.formatAddress(UserAddressDetailsV2.fromJson(x.getDetailsV2()), x.getRegion(), structTypeMap.get(x.getStructType()), COMBINED_ADDRESS_DETAIL_TEMPLATE, null));
            } catch (GeneralSecurityException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void encryptDetailsV2(UserAddress userAddress, UserAddressBo userAddressBo) throws GeneralSecurityException {
        // gcc+mega 一期固定映射
        // 为了保证前端逻辑，先在 gcc+mega 根据产品要求映射字段
        UserAddressDetailsV2 userAddressDetailsV2 = UserAddressDetailsV2.fromJson(userAddressBo.getDetailsV2());
        Optional.ofNullable(userAddressDetailsV2.getField("block")).ifPresent(userAddress::setBuildingNumber);
        Optional.ofNullable(userAddressDetailsV2.getField("unitOrFloor")).ifPresent(userAddress::setUnitNumber);

        // gcc+mega设置detailsV2Encrypt
        if (StringUtils.isNotBlank(userAddressBo.getDetailsV2())) {
            String detailsV2Encrypt = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.DETAILS_V2_KEY_NAME, userAddressBo.getDetailsV2());
            userAddress.setDetailsV2Encrypt(detailsV2Encrypt);
        }
    }

    @Override
    public void checkPoiDistance(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, String region, Map<String, Integer> paramsChangedDic) throws BizException {
        // by region 控制，版本控制
        if (supportCheckPoiDistanceInGccMega(region, paramsChangedDic)) {
            // 判断AddressName, LBS, LBS附近同名的POI 是否匹配逻辑，详情参考https://km.sankuai.com/collabpage/2600362829 视频
            SailorCommonResponse<SailorCLbsSearchFirstAddressView> sailorCommonResponse = null;
            try {
                CatUtils.catMetric("verifyAddress times", String.valueOf(userAddressBo.getUserId()), 1, region);
                // 输入经纬度和街道名称，返回第一个匹配的POI
                sailorCommonResponse = lbsRemoteService.verifyAddressGccMega(userAddressBo, region);
            } catch (Exception e) {
                //rpc异常降级为不校验距离
                log.error("verifyAddress 接口异常，地址反查降级，userAddressBo:{}", JSON.toJSONString(userAddressBo), e);
                return;
            }
            userAddressService.throwIfValidPoiExists(sailorCommonResponse, userAddressBo, region);
        }
    }

    private boolean supportCheckPoiDistanceInGccMega(String region, Map<String, Integer> paramsChangedDic) {
        // region 控制
        if (!configClient.needPoiCheckRegionInEU.contains(region)) {
            return false;
        }
        if (paramsChangedDic == null) {
            return false;
        }

        // 如果所有跟gcc+mega反查有关的参数都为空，返回false
        int count = 0;
        for (String param : configClient.poiCheckRelatedParamsGCC) {
            Integer value = paramsChangedDic.get(param);
            if (value == null || value != 1) {
                count++;
            }
            if (count == configClient.poiCheckRelatedParamsGCC.size()) {
                return false;
            }
        }

        CatUtils.catMetric("manual change address times", String.valueOf(ApiContextHelper.getCommonParam().getUserId()), 1, region);

        //版本控制
        int num = VersionUtil.compareVersion(ApiContextHelper.getCommonParam().getAppVersion(), userAddressCheckDistanceVersionGccMega);
        if (num < 0) {
            return false;
        }

        return true;
    }

    @Override
    public void checkInputFields(SaveUserAddressBo saveUserAddressBo) throws BizException {
        UserAddressBo userAddressBo = saveUserAddressBo.getUserAddressBo();
        SaveOrUpdateUserAddressRequest request = saveUserAddressBo.getSaveOrUpdateUserAddressRequest();
        String region = ApiContextHelper.getCommonParam().getRegion();
        String structTypeStr = structTypeMap.get(userAddressBo.getStructType());
        if (userAddressBo.getDetailsV2().isEmpty()) {
            throw BizException.of(TRespCodeEnum.PARAM_ERROR, "detailsV2 is empty");
        }
        String userAddressDetailsV2Json =  userAddressBo.getDetailsV2();
        boolean isValid = userAddressSchemaService.validateUserAddressDetailsV2JsonBySchema(
                region, structTypeStr, userAddressDetailsV2Json, userAddressBo.getExtra());

        if (!isValid) {
            throw BizException.of(TRespCodeEnum.PARAM_ERROR,
                    I18nClientHolder.basicClient.getText(TRespCodeEnum.PARAM_ERROR.getMsgI18nKey()));
        }
    }
}
