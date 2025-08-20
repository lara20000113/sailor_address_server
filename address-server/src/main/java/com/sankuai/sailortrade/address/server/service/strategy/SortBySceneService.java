package com.sankuai.sailortrade.address.server.service.strategy;

import com.sankuai.sailortrade.address.server.bo.UserAddressBo;

import java.util.List;
import java.util.Set;

public interface SortBySceneService {
    List<UserAddressBo> sortAddressInAddressManagePage(List<UserAddressBo> userAddressBos);

    List<UserAddressBo> sortAddressNotInAddressManagePage(List<UserAddressBo> userAddressBos, Set<Long> outOfServiceOrDeliveryIds, String userLatitude, String userLongitude);
}
