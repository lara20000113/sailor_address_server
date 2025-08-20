package com.sankuai.sailortrade.address.server.service.strategy.impl;

import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.service.strategy.SortBySceneService;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.sankuai.sailortrade.address.server.constant.UserAddressConstant.diff_distance_1000;
import static com.sankuai.sailortrade.address.server.service.impl.UserAddressServiceImpl.filterAddressListWithinDistance;

@Service
@Slf4j
public class SortBySceneServiceImpl implements SortBySceneService {
    // 地址管理页非当前region的地址沉底
    @Override
    public List<UserAddressBo> sortAddressInAddressManagePage(List<UserAddressBo> userAddressBos){
            return userAddressBos.stream()
                    .sorted(Comparator.comparing(UserAddressBo::getRegion, Comparator.comparing(region -> region.equals(ApiContextHelper.getCommonParam().getRegion())))
                            .thenComparing(UserAddressBo::getCtime).reversed())
                    .collect(Collectors.toList());
    }

    // 非地址管理页都是三层排序结构
    @Override
    public List<UserAddressBo> sortAddressNotInAddressManagePage(List<UserAddressBo> userAddressBos, Set<Long> outOfServiceOrDeliveryIds, String userLatitude, String userLongitude){
        // 记录日志和统计
        logAndCountAddresses(outOfServiceOrDeliveryIds, ApiContextHelper.getCommonParam().getRegion());

        // 获取可配送的地址
        List<UserAddressBo> inDeliveryAreaLocationAddress = filterInDeliveryArea(userAddressBos, outOfServiceOrDeliveryIds);

        // 获取与用户之间的距离在1000米内并按由近到远排序的可配送地址
        List<UserAddressBo> inDistanceAddress = filterAddressListWithinDistance(inDeliveryAreaLocationAddress, diff_distance_1000, Double.valueOf(userLatitude), Double.valueOf(userLongitude));

        // 获取与用户之间的距离在1000米外并按使用时间倒序排序的可配送地址
        List<UserAddressBo> outOfDistanceAndInDeliveryAreaAddress = filterOutOfDistanceAndInDeliveryAreaAddress(inDeliveryAreaLocationAddress, inDistanceAddress);

        // 获取不可配送并按创建时间倒序排序地址
        List<UserAddressBo> outOfDeliveryAreaLocationAddress = filterOutOfDeliveryArea(userAddressBos, outOfServiceOrDeliveryIds);

        // 地址数据按顺序加入返回值并更新可配送状态
        return sortAndUpdateStatusForAddress(inDistanceAddress, outOfDistanceAndInDeliveryAreaAddress, outOfDeliveryAreaLocationAddress, ApiContextHelper.getCommonParam());
    }

    private void logAndCountAddresses(Set<Long> outOfServiceOrDeliveryIds, String region) {
        if (CollectionUtils.isNotEmpty(outOfServiceOrDeliveryIds)) {
            log.info("user address querySubmit out of delivery or service location:{}", outOfServiceOrDeliveryIds);
            CatUtils.logCount("address_not_in_delivery_or_service_location_count_query_submit", CollectionUtils.size(outOfServiceOrDeliveryIds), region);
        }
    }

    private List<UserAddressBo> filterInDeliveryArea(List<UserAddressBo> userAddressBos, Set<Long> outOfServiceOrDeliveryIds) {
        return userAddressBos.stream()
                .filter(x -> !outOfServiceOrDeliveryIds.contains(x.getAddressId()))
                .collect(Collectors.toList());
    }

    private List<UserAddressBo> filterOutOfDistanceAndInDeliveryAreaAddress(List<UserAddressBo> inDeliveryAreaLocationAddress, List<UserAddressBo> inDistanceAddress) {
        List<Long> inDistanceAddressIds = inDistanceAddress.stream().map(UserAddressBo::getAddressId).collect(Collectors.toList());
        return inDeliveryAreaLocationAddress.stream()
                .filter(x -> !inDistanceAddressIds.contains(x.getAddressId()))
                .sorted(Comparator.comparingLong(UserAddressBo::getLatestTime).reversed())
                .collect(Collectors.toList());
    }

    private List<UserAddressBo> filterOutOfDeliveryArea(List<UserAddressBo> userAddressBos, Set<Long> outOfServiceOrDeliveryIds) {
        String currentRegion = ApiContextHelper.getCommonParam().getRegion();
        return userAddressBos.stream()
                .filter(x -> outOfServiceOrDeliveryIds.contains(x.getAddressId()))
                .sorted(Comparator
                        .comparing((UserAddressBo x) -> x.getRegion().equals(currentRegion) ? 0 : 1)
                        .thenComparing(UserAddressBo::getRegion)
                        .thenComparing(Comparator.comparingLong(UserAddressBo::getCtime).reversed()))
                .collect(Collectors.toList());
    }

    private List<UserAddressBo> sortAndUpdateStatusForAddress(List<UserAddressBo> inDistanceAddress, List<UserAddressBo> outOfDistanceAndInDeliveryAreaAddress, List<UserAddressBo> outOfDeliveryAreaLocationAddress, ApiCommonParam commonParam) {
        List<UserAddressBo> result = new ArrayList<>();
        result.addAll(inDistanceAddress);
        result.addAll(outOfDistanceAndInDeliveryAreaAddress);

        // lion已经没有isPopUpSortDegradeSwitch开关，移除掉之前无效逻辑
        result.addAll(outOfDeliveryAreaLocationAddress);
        Collections.sort(result, Comparator.comparing((UserAddressBo x) -> x.getRegion().equals(commonParam.getRegion())).reversed());

        Set<Long> outOfDeliveryAreaLocationAddressIds = outOfDeliveryAreaLocationAddress.stream()
                .map(UserAddressBo::getAddressId)
                .collect(Collectors.toSet());

        result.forEach(userAddressBo -> {
            boolean outOfDistance = outOfDeliveryAreaLocationAddressIds.contains(userAddressBo.getAddressId());
            userAddressBo.setDeliveryStatus(outOfDistance ? 1 : 0);
        });
        return result;
    }
}
