package com.sankuai.sailortrade.address.server.task.once;


import com.cip.crane.client.spring.annotation.Crane;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.sailortrade.address.dao.domain.IdMinAndMaxValue;
import com.sankuai.sailortrade.address.dao.domain.ShopAddress;
import com.sankuai.sailortrade.address.server.bcp.service.ShopAddressBcpOperateService;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.GisRemoteService;
import com.sankuai.sailortrade.address.server.shop.dao.ShopAddressDao;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ShopAddressRefresh {

    @Autowired
    private ShopAddressBcpOperateService shopAddressBcpOperateService;

    @Autowired
    private ShopAddressDao shopAddressDao;

    @ConfigValue(key="shop_address_batchquery_size", defaultValue = "1000")
    public int shopAddressBatchQuerySize;

    @ConfigValue(defaultValue = "[542600]")
    public List<Integer> grayFreshSecondCityIds;

    @ConfigValue(defaultValue = "14596")
    public long maxId;

    @Autowired
    private GisRemoteService gisRemoteService;

    @Crane("shop_address_cache_refresh")
    public void shopAddressCacheRefresh() {
        IdMinAndMaxValue minAndMaxIds = shopAddressDao.getIdMinAndMaxIds();
        log.info("#ShopAddressRefresh.shopAddressCacheRefresh# begin, minAndMaxIds:{}", minAndMaxIds);
        long startIndex = minAndMaxIds.getMin();
        long endIndex = Math.min(minAndMaxIds.getMax(), maxId);
        int pageSize = shopAddressBatchQuerySize > 0 ? shopAddressBatchQuerySize : 1;
        while (startIndex <= endIndex) {
            List<ShopAddress> targetShops = shopAddressDao.getShopIdByRange(startIndex, startIndex + pageSize);
            if (CollectionUtils.isEmpty(targetShops)) {
                startIndex += pageSize + 1;
                continue;
            }
            List<Integer> secondCityIds = Lists.newArrayList(targetShops.stream().filter(o -> o.getSecondCityId() > 0).map(ShopAddress::getSecondCityId).collect(Collectors.toSet()));
            Map<Integer, List<Integer>> firstCityIdMap = gisRemoteService.getFirstCityId(secondCityIds);
            for (ShopAddress shopAddress : targetShops) {
                try {
                    if(CollectionUtils.isNotEmpty(grayFreshSecondCityIds) && !grayFreshSecondCityIds.contains(shopAddress.getSecondCityId())){
                        continue;
                    }
                    //update db
                    if(firstCityIdMap != null && CollectionUtils.isNotEmpty(firstCityIdMap.get(shopAddress.getSecondCityId()))){
                        Integer firstCityId = firstCityIdMap.get(shopAddress.getSecondCityId()).get(0);
                        if (firstCityId != null && firstCityId > 0) {
                            shopAddress.setFirstCityId(firstCityId);
                            shopAddress.setUtime(System.currentTimeMillis());
                            shopAddressDao.update(shopAddress);
                        }
                    }
                    //刷新缓存
                    shopAddressBcpOperateService.cacheCheckAndRefresh(shopAddress.getShopId());
                } catch (Exception e){
                    log.error("#ShopAddressRefresh.shopAddressCacheRefresh# shopAddressBcpOperateService.cacheCheckAndRefresh error, shopId:{}", shopAddress.getShopId(), e);
                }
            }
            startIndex += pageSize + 1;
        }
        log.info("#ShopAddressRefresh.shopAddressCacheRefresh# end");
    }
}
