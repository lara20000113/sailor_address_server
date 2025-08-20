package com.sankuai.sailortrade.address.server.service.strategy.impl;

import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftClientProxy;
import com.sankuai.osgexhibition.product.consumer.portal.model.common.BaseResponseDTO;
import com.sankuai.osgexhibition.product.consumer.portal.tservice.address.*;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.constant.UserAddressConstant;
import com.sankuai.sailortrade.address.server.converter.ConverterHelper;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.enums.AddressOperateType;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.service.strategy.IKeemartAddressBizLineHandler;
import com.sankuai.sailortrade.address.server.service.strategy.param.LbsFilterParams;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.stream.Collectors;

import static com.sankuai.sailortrade.address.server.constant.UserAddressConstant.*;

@Service("KeemartAddressBizLineHandler")
@Slf4j
public class KeemartAddressBizLineHandler extends DefaultUserAddressBizLineHandler implements IKeemartAddressBizLineHandler {
    @Resource
    private UserAddressDao userAddressDao;
    @Autowired
    private ConfigClient configClient;
    @Autowired
    SortBySceneServiceImpl sortBySceneServiceImpl;
    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_osgexhibition_portal}",
            filterByServiceName = true, timeout = 1000)
    private AddressTService addressTService;
    @Override
    public List<UserAddressBo> specificSortUserAddress(List<UserAddress> userAddresses, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource, Long poiId, Integer labelIconVersion) throws TException {
        List<UserAddressBo> userAddressBos = userAddresses.stream()
                .map(x -> ConverterHelper.convertPo2Bo(x, configClient.getLabelType2Icon(), configClient.getBlackImgUrls()))
                .collect(Collectors.toList());
        // 小象要求只展示用户所在region的地址
        String region = ApiContextHelper.getCommonParam().getRegion();
        userAddressBos = userAddressBos.stream()
                .filter(userAddressBo -> Objects.equals(region, userAddressBo.getRegion()))
                .collect(Collectors.toList());

        // 约定好scene为500时，直接返回所有地址给keemart
        if (Objects.equals(scene, UserAddressConstant.GetAllAddressInUserScene_osg_Return_All)) {
            return userAddressBos;
        }

        // keemart 首页、提单页逻辑
        LbsFilterParams params = LbsFilterParams.forKeemart(userAddressBos, userLatitude, userLongitude, poiId, KEEMART_ADDRESS_LIST_SCENE_CODE);
        Set<Long> outOfServiceOrDeliveryIds = this.specificLbsFilter(params);
        return sortBySceneServiceImpl.sortAddressNotInAddressManagePage(userAddressBos, outOfServiceOrDeliveryIds, userLatitude, userLongitude);
    }

    @Override
    public void specificSaveCheck(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, int operateType) throws BizException, TException {
        // 校验是否在服务和配送范围内
        checkSaveAddressInDeliveryArea(saveUserAddressBo);
    }

    @Override
    public Set<Long> specificLbsFilter(LbsFilterParams params) throws TException {
        String userLatitude = params.getUserLatitude();
        String userLongitude = params.getUserLongitude();
        List<UserAddressBo> userAddressBos = params.getUserAddressBos();
        Integer keemartSceneCode = params.getKeemartSceneCode();

        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        Long userId = commonParam.getUserId();

        // 构建请求参数
        KeetaCommonParam keetaCommonParam = buildKeetaCommonParam(commonParam, userLatitude, userLongitude);
        List<KeetaUserAddress> keetaUserAddressList = buildKeetaUserAddressList(userAddressBos);

        QueryUserAddressTRequest queryRequest = new QueryUserAddressTRequest();
        queryRequest.setKeetaCommonParam(keetaCommonParam);
        queryRequest.setKeetaUserAddressList(keetaUserAddressList);
        queryRequest.setKeemartAddressScene(keemartSceneCode);

        try {
            BaseResponseDTO<QueryUserAddressTResponse> response = addressTService.queryValidUserAddress(queryRequest);

            return Optional.ofNullable(response)
                    .map(BaseResponseDTO::getData)
                    .map(QueryUserAddressTResponse::getUserAddressInfoList)
                    .map(list -> list.stream()
                            .filter(info -> !Boolean.TRUE.equals(info.getValid()))
                            .map(UserAddressInfo::getAddressId)
                            .collect(Collectors.toSet()))
                    .orElse(Collections.emptySet());
        } catch (TException e) {
            log.error("Error while checking valid user address for KEEMART. UserId: {}", userId);
            throw e;
        }
    }

    private KeetaCommonParam buildKeetaCommonParam(ApiCommonParam commonParam, String userLatitude, String userLongitude) {
        KeetaCommonParam keetaCommonParam = new KeetaCommonParam();
        keetaCommonParam.setUuid(commonParam.getUuid());
        keetaCommonParam.setUserId(commonParam.getUserId());
        keetaCommonParam.setLatitude(Double.parseDouble(userLatitude));
        keetaCommonParam.setLongitude(Double.parseDouble(userLongitude));
        int cityId = StringUtils.isNotBlank(commonParam.getCityId()) ? Integer.parseInt(commonParam.getCityId()) : -1;
        keetaCommonParam.setCityId(cityId);
        keetaCommonParam.setUserIp(commonParam.getUserIp());
        keetaCommonParam.setClientType(commonParam.getClientType());
        keetaCommonParam.setAppVersion(commonParam.getAppVersion());
        keetaCommonParam.setDeviceType(commonParam.getDeviceType());
        keetaCommonParam.setRegion(commonParam.getRegion());
        return keetaCommonParam;
    }

    private List<KeetaUserAddress> buildKeetaUserAddressList(List<UserAddressBo> userAddressBos) {
        List<KeetaUserAddress> keetaUserAddressList = new ArrayList<>();
        for (UserAddressBo userAddressBo : userAddressBos) {
            KeetaUserAddress keetaUserAddress = new KeetaUserAddress();
            if (userAddressBo.getAddressId() != null && userAddressBo.getAddressId() > 0) {
                keetaUserAddress.setAddressId(userAddressBo.getAddressId());
            }
            keetaUserAddress.setLatitude(Double.parseDouble(userAddressBo.getLatitude()));
            keetaUserAddress.setLongitude(Double.parseDouble(userAddressBo.getLongitude()));
            List<AddressAdmin> addressAdminList = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(userAddressBo.getAddressAdminList())) {
                addressAdminList = userAddressBo.getAddressAdminList();
                keetaUserAddress.setCityId(Long.parseLong(addressAdminList.get(1).getName()));
            } else {
                // 当admin_list字段为空时，osg确认采用-1
                keetaUserAddress.setCityId(-1L);
            }
            keetaUserAddress.setRegion(userAddressBo.getRegion());
            keetaUserAddressList.add(keetaUserAddress);
        }
        return keetaUserAddressList;
    }

    private void checkSaveAddressInDeliveryArea(SaveUserAddressBo saveUserAddressBo) throws BizException, TException {

        SaveOrUpdateUserAddressRequest request = saveUserAddressBo.getSaveOrUpdateUserAddressRequest();
        UserAddressBo userAddressBo = saveUserAddressBo.getUserAddressBo();
        List<UserAddressBo> userAddressBos = Collections.singletonList(userAddressBo);
        Long poiId = request.getPoiId();
        String userLatitude = request.getUserLatitude();
        String userLongitude = request.getUserLongitude();
        Integer keemartSceneCode = null;
        //  根据操作类型设置查询请求中的 keemart 地址场景
        if (Objects.equals(request.getOperateType(), AddressOperateType.SAVE.getOperateType())) {
            keemartSceneCode = KEEMART_SAVE_ADDRESS_SCENE_CODE;
        } else if (Objects.equals(request.getOperateType(), AddressOperateType.UPDATE.getOperateType())) {
            keemartSceneCode = KEEMART_UPDATE_ADDRESS_SCENE_CODE;
        }

        // 交餐备注没有经纬度无法做校验
        if (request.getSaveScene() == UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            return;
        }

        LbsFilterParams params = LbsFilterParams.forKeemart(userAddressBos, userLatitude, userLongitude, poiId, keemartSceneCode);
        Set<Long> outOfServiceOrDeliveryIds = specificLbsFilter(params);

        if (CollectionUtils.isNotEmpty(outOfServiceOrDeliveryIds)) {
            CatUtils.catMetric("outOfDeliveryAreaAddressExists", String.valueOf(userAddressBo.getUserId()), 1, request.getBizLine());
            Map<String, String> failTextKeyMap = new HashMap<>();
            failTextKeyMap.put("mainTextKey", "submit_order_address_popup_addresschosenoutofdelivery_maintext1");
            failTextKeyMap.put("subTextKey", "page_locationservice_keemart_outside_20250430");
            failTextKeyMap.put("buttonKey", "address_outofserviceareatoast_button2");
            String errorMessage = String.format("lbs=%s, userId=%d, poiId=%d, create address out of service", request.getBizLine(), userAddressBo.getUserId(), poiId);
            throw BizException.of(TRespCodeEnum.OUT_OF_DELIVERY_AREA, errorMessage, failTextKeyMap);
        }
    }
}
