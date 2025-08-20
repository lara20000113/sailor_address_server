package com.sankuai.sailortrade.address.server.bcp.service;

import com.sankuai.meituan.i18n.constant.MRegion;
import com.sankuai.sailortrade.address.dao.domain.ShopAddress;
import com.sankuai.sailortrade.address.server.bo.ShopAddressBo;
import com.sankuai.sailortrade.address.server.converter.ShopAddressConverter;
import com.sankuai.sailortrade.address.server.shop.cache.ShopAddressCacheHelper;
import com.sankuai.sailortrade.address.server.shop.dao.ShopAddressDao;
import com.sankuai.sailortrade.address.server.utils.CatConstant;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.common.component.utils.GsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author ZhengXu
 * @date 2023/10/13 1:00 下午
 */
@Slf4j
@Service
public class ShopAddressBcpOperateService {

    @Resource
    private ShopAddressCacheHelper shopAddressCacheHelper;

    @Resource
    private ShopAddressDao shopAddressDao;

    public Boolean cacheCheckAndRefresh(Long shopId) {
        // 查缓存
        ShopAddressBo shopAddressFromCache = shopAddressCacheHelper.getShopAddressFromCache(shopId);
        if (Objects.isNull(shopAddressFromCache)) {
            return false;
        }

        // 查库
        ShopAddress shopAddress = shopAddressDao.getShopAddress(shopId, true);
        if (Objects.isNull(shopAddress)) {
            return false;
        }

        // 比对
        boolean result =  Objects.equals(shopAddressFromCache.getAddressName(), shopAddress.getAddressName())
                && Objects.equals(shopAddressFromCache.getLatitude(), shopAddress.getLatitude())
                && Objects.equals(shopAddressFromCache.getLongitude(), shopAddress.getLongitude())
                && Objects.equals(shopAddressFromCache.getSecondCityId(), shopAddress.getSecondCityId())
                && Objects.equals(shopAddressFromCache.getThirdCityId(), shopAddress.getThirdCityId())
                && Objects.equals(shopAddressFromCache.getValid(), shopAddress.getValid())
                && Objects.equals(shopAddressFromCache.getExtra(), shopAddress.getExtra())
                && Objects.equals(shopAddressFromCache.getSource(), shopAddress.getSource())
                && Objects.equals(shopAddressFromCache.getFirstCityId(), shopAddress.getFirstCityId())
                && Objects.equals(shopAddressFromCache.getRegion(), shopAddress.getRegion())
                && Objects.equals(shopAddressFromCache.getPostCode(), shopAddress.getPostCode());

        // 缓存不一致刷新缓存
        if (!result) {
            log.warn("ShopAddressBcpOperateService.cacheCheckAndRefresh [缓存跟数据库不一致] shopId={} shopAddressFromCache={} shopAddress={}",
                    shopId, GsonUtils.toJson(shopAddressFromCache), GsonUtils.toJson(shopAddress));
            this.cacheRefresh(shopId);
        }

        // 打点
        String region = null;
        try {
            region = MRegion.getRegionByCityId(shopAddress.getSecondCityId());
        } catch (Exception e) {
            log.warn("ShopAddressBcpOperateService.cacheCheckAndRefresh#MRegion.getRegionByCityId failed, cityId:{}", shopAddress.getSecondCityId());
        }
        CatUtils.catMetric(CatConstant.SHOP_ADDRESS_CACHE_BCP_CHECK, Boolean.toString(result), 1, region);

        return !result;
    }

    private void cacheRefresh(Long shopId) {
        // 清除缓存
        shopAddressCacheHelper.deleteShopAddressCache(shopId);

        // 查库
        ShopAddress shopAddress = shopAddressDao.getShopAddress(shopId, true);
        if (Objects.isNull(shopAddress)) {
            return;
        }
        ShopAddressBo shopAddressBo = ShopAddressConverter.INSTANCE.po2bo(shopAddress);

        // 更新缓存
        shopAddressCacheHelper.setShopAddressToCache(shopAddressBo);
    }

}
