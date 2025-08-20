package com.sankuai.sailortrade.address.server.thrift.impl;

import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftServerPublisher;
import com.sankuai.meituan.i18n.enums.BizLineEnum;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.user.dto.NamePhoneItem;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import com.sankuai.sailortrade.address.client.user.request.*;
import com.sankuai.sailortrade.address.client.user.response.*;
import com.sankuai.sailortrade.address.client.user.service.UserAddressThriftService;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.constant.UserAddressConstant;
import com.sankuai.sailortrade.address.server.converter.UserAddressConverter;
import com.sankuai.sailortrade.address.server.dto.PhoneReplaceZeroCond;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.enums.RelocateLogicType;
import com.sankuai.sailortrade.address.server.filter.ProviderFilter;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.mcc.GraySwitchConfig;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.service.UserAddressService;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.RelocateUtil;
import com.sankuai.sailortrade.address.server.utils.RhinoUtil;
import com.sankuai.sailortrade.address.server.validator.SaveOrUpdateUserAddressValidator;
import com.sankuai.sailortrade.address.server.validator.UserAddressValidator;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import com.sankuai.sailortrade.utils.VersionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.stream.Collectors;

import static com.google.common.base.Preconditions.checkArgument;
import static com.sankuai.sailortrade.address.server.validator.UserAddressValidator.relocationArgValidate;
/**
 * 修改或删除端口号时，需要同时修改 plusboot.yaml 文件中的 CHECK_THRIFT_PORTS 配置项
 * 更多说明请看文档 <a href =https://km.sankuai.com/page/164817650>thrift 说明文档</a>
 */

/**
 * @author : panzm
 * Created on 2022/12/30
 */
@ThriftServerPublisher(port = 8411, enableExtendProperty = true, filters = {ProviderFilter.class})
@Slf4j
public class UserAddressThriftServiceImpl implements UserAddressThriftService {

    @Resource
    private UserAddressService userAddressService;
    @Resource
    private LbsRemoteService lbsRemoteService;

    @Autowired
    private ConfigClient configClient;

    @Override
    public BaseResponse<GetAddressPopUpDataResponse> getAddressPopUpData(GetAddressPopUpDataRequest request) throws TException {
        BaseResponse<GetAddressPopUpDataResponse> response = new BaseResponse<>();
        GetAddressPopUpDataResponse addressPopUpData = userAddressService.getAddressPopUpData(request.getScene(),
                request.getUserLatitude(), request.getUserLongitude(), request.getClientLastChoose(), request.getLabelIconVersion());
        response.success(addressPopUpData);
        return response;
    }

    @Override
    public BaseResponse<GetAddressPopUpDataResponse> getAddressPopUpData2(GetAddressPopUpDataRequest request) throws TException {
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        // 版控 >=2.1.400
        boolean newStyle = VersionUtil.compareVersion(ApiContextHelper.getCommonParam().getAppVersion(), configClient.getExpPopUpV2AppVersion()) >= 0;
        BaseResponse<GetAddressPopUpDataResponse> response = new BaseResponse<>();
        GetAddressPopUpDataResponse addressPopUpData = userAddressService.getAddressPopUpData2(request.getScene(),
                request.getUserLatitude(), request.getUserLongitude(), request.getClientLastChoose(), request.getOpenLocation(), newStyle, request.getLabelIconVersion());
        response.success(addressPopUpData);
        return response;
    }

    // please see the logic in relocateAddress when businessCode=2,
    @Deprecated
    @Override
    public BaseResponse<GetUserAddressInDistanceResponse> getUserAddressInDistance(GetUserAddressInDistanceRequest request) throws TException {
        BaseResponse<GetUserAddressInDistanceResponse> response = new BaseResponse<>();

        UserAddressBo userAddressBo = userAddressService.getUserAddressInDistance(request.getUserLatitude(), request.getUserLongitude());
        GetUserAddressInDistanceResponse userAddressInDistanceResponse = new GetUserAddressInDistanceResponse();
        userAddressInDistanceResponse.setUserAddressDto(UserAddressConverter.INSTANCE.bo2Dto(userAddressBo));
        response.success(userAddressInDistanceResponse);
        return response;
    }

    @Override
    public BaseResponse<GetNearbyShopResponse> getNearbyShop(GetNearbyShopRequest request) throws TException {
        BaseResponse<GetNearbyShopResponse> response = new BaseResponse<>();
        GetNearbyShopResponse getNearbyShopResponse = userAddressService.getNearbyShop(request.getUserLatitude(), request.getUserLongitude());
        response.success(getNearbyShopResponse);
        return response;
    }

    @Override
    public BaseResponse<JudgeServiceAreaResponse> judgeServiceArea(JudgeServiceAreaRequest request) throws TException {
        BaseResponse<JudgeServiceAreaResponse> response = new BaseResponse<>();
        JudgeServiceAreaResponse judgeServiceAreaResponse = userAddressService.judgeServiceArea(request.getUserLatitude(), request.getUserLongitude());
        response.success(judgeServiceAreaResponse);
        return response;
    }

    @Override
    public BaseResponse<SaveOrUpdateUserAddressResponse> saveOrUpdateUserAddress(SaveOrUpdateUserAddressRequest request) throws TException {
        BaseResponse<SaveOrUpdateUserAddressResponse> response = new BaseResponse<>();
        preSaveAddress(request.getUserAddress());
        SaveOrUpdateUserAddressValidator.validateArgument(request, configClient.isCheckPhoneDegrade());
        UserAddressDto userAddress = request.getUserAddress();
        if (request.getOperateType() == 2) {
            checkArgument(userAddress.getAddressId() > 0, "");
        }

        UserAddressBo userAddressBo = UserAddressConverter.INSTANCE.dto2Bo(userAddress);
        checkArgument(userAddressBo.getUserId() > 0, "nouidparam");
        SaveUserAddressBo saveUserAddressBo = new SaveUserAddressBo();
        saveUserAddressBo.setUserAddressBo(userAddressBo);
        saveUserAddressBo.setSaveOrUpdateUserAddressRequest(request);
        // 写快照灰度控制
        if(GraySwitchConfig.USER_ADDRESS_SNAPSHOT_GRAY_SWITCH.canShowNewBizEntryByThousand(userAddressBo.getUserId())) {
            // 写快照表
            SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressResponse = userAddressService.saveOrUpdateUserAddressWithSnapshot(saveUserAddressBo);
            response.success(saveOrUpdateUserAddressResponse);
            return response;
        }
        SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressResponse = userAddressService.saveOrUpdateUserAddress(saveUserAddressBo);
        response.success(saveOrUpdateUserAddressResponse);
        return response;
    }

    @Override
    public BaseResponse<SaveOrUpdateUserAddressResponse> saveOrUpdateUserAddressV2(SaveOrUpdateUserAddressRequest request) throws TException, GeneralSecurityException {
        BaseResponse<SaveOrUpdateUserAddressResponse> response = new BaseResponse<>();
        SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressResponse;

        // 写快照表
        saveOrUpdateUserAddressResponse = userAddressService.saveOrUpdateUserAddressWithSnapshotV2(request);
        response.success(saveOrUpdateUserAddressResponse);
        return response;


    }

    public void preSaveAddress(UserAddressDto userAddress) {
        // {"966":{"len":10,"ignoreLen":false}}
        Map<String, PhoneReplaceZeroCond> iter2PhoneZeroReplaceMap = configClient.getIter2PhoneZeroReplaceMap();
        PhoneReplaceZeroCond cond = iter2PhoneZeroReplaceMap.get(userAddress.getInterCode());
        if (cond == null) {
            return;
        }
        String phone = userAddress.getPhone();
        if ((cond.isIgnoreLen() || cond.getLen() == phone.length()) && phone.startsWith(UserAddressConstant.ZERO)) {
            log.info("#UserAddressThriftServiceImpl.preSaveAddress#replaceZero, phone:{}", phone);
            userAddress.setPhone(phone.replaceFirst("0", ""));
            CatUtils.logEvent(CatUtils.ADDRESS_SAVE, "replaceZero");
        }
    }

    @Override
    public BaseResponse<String> deleteUserAddress(DeleteUserAddressRequest request) throws TException {
        BaseResponse<String> response = new BaseResponse<>();
        Long userId = ApiContextHelper.getCommonParam().getUserId();
        checkArgument(userId != null && userId > 0, "");
        Long addressId;
        //没有传addressId代表删除用户下的所有地址
        if (StringUtils.isBlank(request.getAddressId())) {
            addressId = null;
        } else {
            addressId = Long.valueOf(request.getAddressId());
        }
        userAddressService.deleteUserAddress(addressId, userId);
        log.info("#UserAddressThriftServiceImpl.deleteUserAddress, uuid:{}", ApiContextHelper.getCommonParam().getUuid());
        response.success();
        return response;
    }

    @Override
    public BaseResponse<GetUserAddressResponse> getUserAddress(GetUserAddressRequest request) throws TException, GeneralSecurityException {
        BaseResponse<GetUserAddressResponse> response = new BaseResponse<>();
        UserAddressValidator.getUserAddressArgValidate(request);

        long addressId = Long.valueOf(request.getAddressId());
        UserAddressBo userAddressBo = userAddressService.getUserAddress(addressId, ApiContextHelper.getCommonParam().getUserId());
        GetUserAddressResponse getRecommendAddressResponse = new GetUserAddressResponse();
        getRecommendAddressResponse.setUserAddressDto(UserAddressConverter.INSTANCE.bo2Dto(userAddressBo));
        response.success(getRecommendAddressResponse);
        return response;
    }

    @Override
    public BaseResponse<GetUserAddressResponse> getUserAddressV2(GetUserAddressRequest request) throws TException, GeneralSecurityException {
        BaseResponse<GetUserAddressResponse> response = getUserAddress(request);
        GetUserAddressResponse data = response.getData();
        if (Objects.isNull(data) || Objects.isNull(data.getUserAddressDto())) {
            CatUtils.logCount("user_address_not_exist_can_not_get_snapshot_for_it",1);
        }
        if(data == null || data.getUserAddressDto() == null) {
            return response;
        }
        UserAddressDto userAddressDto = data.getUserAddressDto();
        userAddressDto.setPhone(null);
        userAddressDto.setAddressLocation(null);
        userAddressDto.setUnitNumber(null);
        userAddressDto.setBuildingNumber(null);
        userAddressDto.setAddressDetail(null);
        return response;
    }


    @Override
    public BaseResponse<GetAllAddressInUserResponse> getAllAddressInUser(GetAllAddressInUserRequest request) throws TException {
        BaseResponse<GetAllAddressInUserResponse> response = new BaseResponse<>();
        UserAddressValidator.getAllAddressInUserRequestArgValidate(request);

        List<UserAddressBo> userAddressBos = userAddressService.getAllAddressInUser(
                ApiContextHelper.getCommonParam().getUserId(),
                request.getScene(), request.getShopId(),
                request.getUserLatitude(), request.getUserLongitude(), request.getOrderSource());
        GetAllAddressInUserResponse getAllAddressInUserResponse = new GetAllAddressInUserResponse();
        getAllAddressInUserResponse.setUserAddressDtos(userAddressBos.stream().map(x -> UserAddressConverter.INSTANCE.bo2Dto(x)).collect(Collectors.toList()));
        //用户地址条数是否到达上限
        Integer countLimit = LionKeyEnum.USER_ADDRESS_COUNT_LIMIT.getIntegerValue();
        getAllAddressInUserResponse.setUpperLimit(userAddressBos.size() >= countLimit);

        Map<String, String> extra = new HashMap<>();
        getAllAddressInUserResponse.setExtra(extra);
        extra.put("addressOptSwitch", "1");

        response.success(getAllAddressInUserResponse);
        return response;
    }

    @Override
    public BaseResponse<GetAllAddressInUserResponse> getAllAddressInUserV2(GetAllAddressInUserRequestV2 request) throws TException {
        BaseResponse<GetAllAddressInUserResponse> response = new BaseResponse<>();
        UserAddressValidator.getAllAddressInUserRequestArgValidateV2(request);

        List<UserAddressBo> userAddressBos;
        // 小象流量和灰度流量使用v2接口
        if(Objects.equals(request.getBizLine(), BizLineEnum.KEEMART.getCode()) || GraySwitchConfig.USER_ADDRESS_V2_MIGRATION_GRAY_SWITCH.canShowNewBizEntryByThousand(ApiContextHelper.getCommonParam().getUserId())) {
            log.info("migration getAllAddressInUserV2, userId:{}", ApiContextHelper.getCommonParam().getUserId());
            CatUtils.logCount("new_version_getAllAddressInUserV2",1, ApiContextHelper.getCommonParam().getRegion());
            userAddressBos = userAddressService.getAllAddressInUserV2(
                    ApiContextHelper.getCommonParam().getUserId(),
                    request.getScene(), request.getShopId(),
                    request.getUserLatitude(), request.getUserLongitude(), request.getOrderSource(), request.getBizLine(), request.getPoiId(), request.getLabelIconVersion());
        } else {
            log.info("migration getAllAddressInUser, userId:{}", ApiContextHelper.getCommonParam().getUserId());
            CatUtils.logCount("new_version_getAllAddressInUser",1, ApiContextHelper.getCommonParam().getRegion());
            userAddressBos = userAddressService.getAllAddressInUser(
                    ApiContextHelper.getCommonParam().getUserId(),
                    request.getScene(), request.getShopId(),
                    request.getUserLatitude(), request.getUserLongitude(), request.getOrderSource());
        }

        GetAllAddressInUserResponse getAllAddressInUserResponse = new GetAllAddressInUserResponse();
        getAllAddressInUserResponse.setUserAddressDtos(userAddressBos.stream().map(x -> UserAddressConverter.INSTANCE.bo2Dto(x)).collect(Collectors.toList()));
        //用户地址条数是否到达上限
        Integer countLimit = LionKeyEnum.USER_ADDRESS_COUNT_LIMIT.getIntegerValue();
        getAllAddressInUserResponse.setUpperLimit(userAddressBos.size() >= countLimit);

        Map<String, String> extra = new HashMap<>();
        getAllAddressInUserResponse.setExtra(extra);
        extra.put("addressOptSwitch", "1");

        response.success(getAllAddressInUserResponse);
        return response;
    }

    @Override
    public BaseResponse<GetRecommendAddressResponse> getRecommendAddress(GetRecommendAddressRequest request) throws TException {
        BaseResponse<GetRecommendAddressResponse> response = new BaseResponse<>();
        UserAddressValidator.getRecommendAddressArgValidate(request);
        UserAddressBo userAddressBo = userAddressService.getRecommendAddress(request.getUserId(), request.getShopId(),
                request.getLatitude(), request.getLongitude(), request.getOrderSource(), request.getCityId(), request.getRegion());
        GetRecommendAddressResponse getRecommendAddressResponse = new GetRecommendAddressResponse();
        getRecommendAddressResponse.setUserAddressDto(UserAddressConverter.INSTANCE.bo2Dto(userAddressBo));
        response.success(getRecommendAddressResponse);
        return response;
    }

    @Override
    public BaseResponse<List<NamePhoneItem>> getNamePhoneList(GetNamePhoneRequest request) throws TException {
        checkArgument(request.getUserId() > 0, "");
        List<NamePhoneItem> namePhoneList = userAddressService.getNamePhoneList(request.getUserId());
        BaseResponse<List<NamePhoneItem>> response = new BaseResponse<>();
        response.success(namePhoneList);
        return response;
    }

    @Override
    public BaseResponse<RelocationAddressResponse> relocateAddress(RelocationAddressRequest request) throws TException {
        CatUtils.catRelocateEntry(request);

        BaseResponse<RelocationAddressResponse> response = new BaseResponse<>();
        RelocationAddressResponse relocationAddressResponse = new RelocationAddressResponse();
        // 添加限流逻辑
        String entrance = "zxy" + "-" + "rhino" + "-" + "relocateAddress";
        if (!RhinoUtil.isPass(entrance)) {
            log.warn("Relocation request rate limit exceeded for request: {}", request);
            relocationAddressResponse.setExtMsg("Relocation request rate limit exceeded. Please try again later.");
            response.setCode(50200);
            response.setMessage("Rate limit exceeded");
            response.setData(relocationAddressResponse);
            return response;
        }


        // verify the params
        relocationArgValidate(request);
        RelocateLogicType relocateLogicType = RelocateLogicType.getEnumByCode(request.getBusinessCode());
        checkArgument(relocateLogicType != null, "invalid businessCode");


        // get the nearest user address in 300m
        // this is same with "getUserAddressInDistance" which is going to be @Deprecated.
        if (relocateLogicType.equals(RelocateLogicType.GetNearestAddressByLbs) ) {
            UserAddressBo userAddressBo = userAddressService.getUserAddressInDistance(request.getUserLatitude(), request.getUserLongitude());
            RelocationAddressResponse respValue = RelocateUtil.buildResp(request);
            respValue.setUserAddressDto(UserAddressConverter.INSTANCE.bo2Dto(userAddressBo));
            response.success(respValue);

            CatUtils.catRelocateExit(respValue);
            return response;
        }

        // compare the 2 lbs, and return the best
        RelocationAddressResponse respValue = userAddressService.compareLbsAndRelocateBestAddr(request);
        response.success(respValue);

        CatUtils.catRelocateExit(respValue);
        return response;
    }
}
