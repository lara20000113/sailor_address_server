package com.sankuai.sailortrade.address.server.shop.service;

import com.sankuai.sailortrade.address.client.shop.response.GetShopIdListByPointResponse;
import com.sankuai.sailortrade.address.server.bo.ShopAddressBo;

import java.util.List;

public interface ShopAddressService {


    ShopAddressBo getShopAddress(Long shopId, Boolean fromMaster);

    boolean saveOrUpdateShopAddress(ShopAddressBo shopAddressBo);

    List<ShopAddressBo> batchGetShopAddress(List<Long> shopIds);

    List<Long> getShopAddressByPoint(String point, Integer cityId);
}
