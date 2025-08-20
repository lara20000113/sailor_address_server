package com.sankuai.sailortrade.address.server.shop.service;

import com.sankuai.sailortrade.address.dao.domain.ShopAddress;
import com.sankuai.sailortrade.address.server.bo.ShopAddressBo;
import com.sankuai.sailortrade.address.server.constant.ThreadPoolConstant;
import com.sankuai.sailortrade.address.server.converter.ShopAddressConverter;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.shop.cache.ShopAddressCacheHelper;
import com.sankuai.sailortrade.address.server.shop.dao.ShopAddressDao;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.GrayUtilHelper;
import com.sankuai.sailortrade.address.server.utils.LoggerUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : panzm
 * Created on 2023/1/3
 */
@Service
@Slf4j
public class ShopAddressServiceImpl implements ShopAddressService {

    @Resource
    private ShopAddressDao shopAddressDao;

    @Resource
    private ShopAddressCacheHelper shopAddressCacheHelper;

    @Autowired
    private ConfigClient configClient;

    @Autowired
    private LbsRemoteService lbsRemoteService;

    private final long SLOW_THRESHOLD_MS = 100L;

    @Override
    public ShopAddressBo getShopAddress(Long shopId, Boolean fromMaster) {
        ShopAddressBo shopAddressBo = shopAddressCacheHelper.getShopAddressFromCache(shopId);
        if (shopAddressBo == null) {
            Boolean masterSwitch = LionKeyEnum.SHOP_ADDRESS_CACHE_REFRESH_BY_MASTER_SWITCH.getBooleanValue();
            //开关控制缓存更新时候的查询是不是强制走主库
            if (masterSwitch) {
                fromMaster = true;
            }
            ShopAddress shopAddress = shopAddressDao.getShopAddress(shopId, fromMaster);
            shopAddressBo = ShopAddressConverter.INSTANCE.po2bo(shopAddress);
            shopAddressCacheHelper.setShopAddressToCache(shopAddressBo);
        }
        return shopAddressBo;

    }

    @Override
    public List<ShopAddressBo> batchGetShopAddress(List<Long> shopIds) {
        if (CollectionUtils.isEmpty(shopIds)) {
            return new ArrayList<>();
        }
        if (shopIds.size() > 100) {
            return new ArrayList<>();
        }
        long startCache = System.currentTimeMillis();
        Map<Long, ShopAddressBo> shopAddressBoMap = shopAddressCacheHelper.batchGetShopAddressFromCache(shopIds);
        // 打印long cache耗时
        long cacheCost = System.currentTimeMillis() - startCache;
        if (cacheCost > SLOW_THRESHOLD_MS) {
            log.warn("batchGetShopAddressFromCache slow cost:{}ms, shopIds size:{}", cacheCost, shopIds.size());
        }

        List<Long> notInCache = shopIds.stream().filter(x -> !shopAddressBoMap.keySet().contains(x)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(notInCache)) {
            Boolean masterSwitch = LionKeyEnum.SHOP_ADDRESS_CACHE_REFRESH_BY_MASTER_SWITCH.getBooleanValue();

            long startDb = System.currentTimeMillis();
            //开关控制缓存更新时候的查询是不是强制走主库
            List<ShopAddress> shopAddressList = shopAddressDao.batchGetShopAddress(notInCache, masterSwitch);
            // 打印long query db耗时
            long dbCost = System.currentTimeMillis() - startDb;
            if (dbCost > SLOW_THRESHOLD_MS) {
                log.warn("batchGetShopAddress slow cost:{}ms, shopIds size:{}", dbCost, notInCache.size());
            }

            Map<Long, ShopAddressBo> shopAddressInDb = shopAddressList.stream().collect(Collectors.toMap(ShopAddress::getShopId, x -> ShopAddressConverter.INSTANCE.po2bo(x), (k1, k2) -> k1));

            long startSetCache = System.currentTimeMillis();
            shopAddressInDb.forEach((k, v) -> shopAddressCacheHelper.setShopAddressToCache(v));
            // 打印set to cache耗时
            long setCacheCost = System.currentTimeMillis() - startSetCache;
            if (setCacheCost > SLOW_THRESHOLD_MS) {
                log.warn("setShopAddressToCache slow cost:{}ms, shopIds size:{}", setCacheCost, shopAddressInDb.size());
            }

            shopAddressBoMap.putAll(shopAddressInDb);
        }
        return new ArrayList(shopAddressBoMap.values());
    }

    @Override
    public List<Long> getShopAddressByPoint(String polygon, Integer cityId) {
        if (StringUtils.isEmpty(polygon)) {
            return new ArrayList<>();
        }
        boolean gray = GrayUtilHelper.isGray(configClient.getSelectByPointGrayThreshold());
        if (gray) {
            List<Long> shopIds = lbsRemoteService.getShopIdByPolygon(polygon);
            if (configClient.isSelectPointDiffSwitch()) {
                ThreadPoolConstant.SELECT_POINT_DIFF_EXECUTOR_POOL.execute(() -> {
                    List<Long> shopIdDB = shopAddressDao.getShopIdListByPoint(polygon, cityId);
                    List<Long> onlyInShopIds = new ArrayList<>(CollectionUtils.subtract(shopIds, shopIdDB));
                    List<Long> onlyInShopIdDB = new ArrayList<>(CollectionUtils.subtract(shopIdDB, shopIds));
                    boolean existDiff = CollectionUtils.isNotEmpty(onlyInShopIds) || CollectionUtils.isNotEmpty(onlyInShopIdDB);
                    if (existDiff) {
                        log.error("#ShopAddressServiceImpl.getShopAddressByPoint#diff failed, shopIds:{}, shopIdDB:{}, onlyInShopIds:{}, onlyInShopIdDB:{}", shopIds, shopIdDB, onlyInShopIds, onlyInShopIdDB);
                    }
                    CatUtils.batchLogEvent(CatUtils.SHOP_ADDRESS_QUERY, "polygon_diff", 1, existDiff ? 1 : 0);
                });
            }
            return shopIds;
        }
        return shopAddressDao.getShopIdListByPoint(polygon, cityId);
    }

    @Override
    public boolean saveOrUpdateShopAddress(ShopAddressBo shopAddressBo) {
        ShopAddress shopAddress = shopAddressDao.getShopAddress(shopAddressBo.getShopId(), true);
        ShopAddress newShopAddress = ShopAddressConverter.INSTANCE.bo2po(shopAddressBo);
        long now = Instant.now().toEpochMilli();
        if (shopAddress == null) {
            newShopAddress.setCtime(now);
            newShopAddress.setUtime(now);
            newShopAddress.setValid(true);
            shopAddressDao.save(newShopAddress);
        } else {
            newShopAddress.setUtime(now);
            shopAddressDao.update(newShopAddress);
        }
        shopAddressCacheHelper.deleteShopAddressCache(newShopAddress.getShopId());

        // 变更记录埋点
        LoggerUtils.loggerShopAddressChangeLog(newShopAddress);

        return true;
    }
}
