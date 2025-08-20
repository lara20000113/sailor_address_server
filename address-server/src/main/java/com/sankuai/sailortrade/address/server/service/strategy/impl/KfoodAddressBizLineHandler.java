package com.sankuai.sailortrade.address.server.service.strategy.impl;

import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.constant.UserAddressConstant;
import com.sankuai.sailortrade.address.server.converter.ConverterHelper;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.remote.ScmRemoteService;
import com.sankuai.sailortrade.address.server.service.SensitiveDataService;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressSchemaServiceImpl;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressServiceImpl;
import com.sankuai.sailortrade.address.server.service.strategy.IKfoodAddressBizLineHandler;
import com.sankuai.sailortrade.address.server.service.strategy.IUserAddressRegionHandler;
import com.sankuai.sailortrade.address.server.service.strategy.UserAddressRegionHandlerFactory;
import com.sankuai.sailortrade.address.server.service.strategy.param.LbsFilterParams;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.sankuai.sailortrade.address.server.constant.UserAddressSchemaConstant.structTypeMap;

@Service("KfoodAddressBizLineHandler")
@Slf4j
public class KfoodAddressBizLineHandler extends DefaultUserAddressBizLineHandler implements IKfoodAddressBizLineHandler {
    @Resource
    private UserAddressDao userAddressDao;
    @Autowired
    private ConfigClient configClient;
    @Autowired
    private ScmRemoteService scmRemoteService;
    @Autowired
    private LbsRemoteService lbsRemoteService;
    @Autowired
    SortBySceneServiceImpl sortBySceneServiceImpl;
    @Autowired
    private UserAddressSchemaServiceImpl userAddressSchemaService;
    @Lazy
    @Autowired
    private UserAddressServiceImpl userAddressService;
    @Autowired
    private SensitiveDataService sensitiveDataService;
    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;
    @Autowired
    private UserAddressRegionHandlerFactory userAddressRegionHandlerFactory;
    @Override
    public List<UserAddressBo> specificSortUserAddress(List<UserAddress> userAddresses, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource, Long poiId, Integer labelIconVersion) throws TException {
        List<UserAddressBo> userAddressBos = userAddresses.stream()
                .map(x -> {
                    try {
                        return ConverterHelper.convertPo2BoV2(x, labelIconVersion);
                    } catch (Exception e) {
                        log.error("Failed to convertPo2BoV2 address: {}, userId: {}", x.getId(), x.getUserId(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // kfood 地址管理页逻辑，不同region沉底
        if (Objects.equals(scene, UserAddressConstant.GetAllAddressInUserScene_Address_Manager)) {
            return sortBySceneServiceImpl.sortAddressInAddressManagePage(userAddressBos);
        }

        // kfood 首页、提单页逻辑，三层排序
        LbsFilterParams params = LbsFilterParams.forKfood(userAddressBos, userLatitude, userLongitude, shopId, orderSource, scene);
        Set<Long> outOfServiceOrDeliveryIds = this.specificLbsFilter(params);
        return sortBySceneServiceImpl.sortAddressNotInAddressManagePage(userAddressBos, outOfServiceOrDeliveryIds, userLatitude, userLongitude);
    }

    @Override
    public Set<Long> specificLbsFilter(LbsFilterParams params) {
        List<UserAddressBo> userAddressBos = params.getUserAddressBos();
        String userLatitude = params.getUserLatitude();
        String userLongitude = params.getUserLongitude();
        Long shopId = params.getShopId();
        Integer saveScene = params.getSaveScene();
        Integer orderSource = params.getOrderSource();
        Set<Long> outOfServiceOrDeliveryIds = new HashSet<>();
        Integer cityId = StringUtils.isNotBlank(ApiContextHelper.getCommonParam().getCityId()) ? Integer.parseInt(ApiContextHelper.getCommonParam().getCityId()) : null;
        String region = ApiContextHelper.getCommonParam().getRegion();

        // 首页、提单页、地址管理页都需要校验服务范围，服务范围的校验也包含了禁止围栏
        List<Long> outOfServiceAddressIds = scmRemoteService.addressOutOfServiceBatch(userAddressBos, cityId, region, userLatitude, userLongitude);

        // 只有提单页校验商家配送范围
        Set<Long> outOfDeliveryAreaIds = new HashSet<>();
        if (shopId != null && shopId > 0 && Objects.equals(saveScene, UserAddressConstant.GetAllAddressInUserScene_Submit_Page)) {
            List<UserAddressBo> tmpUserAddressBos = userAddressBos.stream()
                    .map(bo -> {
                        UserAddressBo tmpUserAddressBo = new UserAddressBo();
                        tmpUserAddressBo.setAddressId(bo.getAddressId() == null ? Instant.now().toEpochMilli() : bo.getAddressId());
                        tmpUserAddressBo.setLatitude(bo.getLatitude());
                        tmpUserAddressBo.setLongitude(bo.getLongitude());
                        return tmpUserAddressBo;
                    })
                    .collect(Collectors.toList());
            outOfDeliveryAreaIds = lbsRemoteService.filterOutOfDeliveryAreaLocation(shopId, tmpUserAddressBos, userLatitude, userLongitude, orderSource, cityId, region, null);
        }
        outOfServiceOrDeliveryIds.addAll(outOfServiceAddressIds);
        outOfServiceOrDeliveryIds.addAll(outOfDeliveryAreaIds);
        return outOfServiceOrDeliveryIds;
    }

    @Override
    public void specificSaveCheck(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, int operateType) throws BizException, TException {
        // 交餐备注场景不用校验
        if (saveUserAddressBo.getSaveOrUpdateUserAddressRequest().getSaveScene() == UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            return;
        }
        // 校验是否在服务和配送范围内
        checkSaveAddressInDeliveryArea(saveUserAddressBo);

        // by region 进行poi反查纠偏, gcc+mega 根据schema对输入框内容做校验
        IUserAddressRegionHandler userAddressRegionHandler = userAddressRegionHandlerFactory.getHandler(ApiContextHelper.getCommonParam().getRegion());
        userAddressRegionHandler.checkInputFields(saveUserAddressBo);
        userAddressRegionHandler.checkPoiDistance(saveUserAddressBo, userAddressBo, ApiContextHelper.getCommonParam().getRegion(), saveUserAddressBo.getSaveOrUpdateUserAddressRequest().getParamsChangedDic());

    }

    private void checkSaveAddressInDeliveryArea(SaveUserAddressBo saveUserAddressBo) throws BizException {
        SaveOrUpdateUserAddressRequest request = saveUserAddressBo.getSaveOrUpdateUserAddressRequest();
        UserAddressBo userAddressBo = saveUserAddressBo.getUserAddressBo();
        List<UserAddressBo> userAddressBos = Collections.singletonList(userAddressBo);
        Long shopId = request.getShopId();
        String userLatitude = request.getUserLatitude();
        String userLongitude = request.getUserLongitude();
        Integer orderSource = request.getOrderSource();
        int scene = request.getSaveScene();

        // 交餐备注没有经纬度无法做校验
        if (request.getSaveScene() == UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE) {
            return;
        }

        LbsFilterParams params = LbsFilterParams.forKfood(userAddressBos, userLatitude, userLongitude, shopId, orderSource, scene);
        Set<Long> outOfServiceOrDeliveryIds = this.specificLbsFilter(params);

        if (CollectionUtils.isNotEmpty(outOfServiceOrDeliveryIds)) {
            CatUtils.catMetric("outOfDeliveryAreaAddressExists", String.valueOf(userAddressBo.getUserId()), 1, request.getBizLine());
            Map<String, String> failTextKeyMap = new HashMap<>();
            failTextKeyMap.put("mainTextKey", "submit_order_address_popup_addresschosenoutofdelivery_maintext1");
            failTextKeyMap.put("subTextKey", "submit_order_address_popup_addresschosenoutofdelivery_subtext1");
            failTextKeyMap.put("buttonKey", "address_outofserviceareatoast_button2");
            String errorMessage = String.format("lbs=%s, userId=%d, shopId=%d, create address out of service", request.getBizLine(), userAddressBo.getUserId(), shopId);
            throw BizException.of(TRespCodeEnum.OUT_OF_DELIVERY_AREA, errorMessage, failTextKeyMap);
        }
    }
}
