package com.sankuai.sailortrade.address.server.shop.cache;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.sankuai.sailortrade.address.server.bo.ShopAddressBo;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ZhengXu
 * @date 2023/10/13 1:04 下午
 */
@Slf4j
@Service
public class ShopAddressCacheHelper {

    @Resource
    private RedisStoreClient redisStoreClient;
    private static String SHOP_ADDRESS_CATEGORY = "sailor_address_shop";

    public ShopAddressBo getShopAddressFromCache(Long shopId) {
        StoreKey storeKey = new StoreKey(SHOP_ADDRESS_CATEGORY, shopId);
        try {
            Object result = redisStoreClient.get(storeKey);
            if (result == null) {
                return null;
            }
            return Jsons.parse((String) result, ShopAddressBo.class);
        } catch (Exception e) {
            log.error("redisStoreClient.get error, key:{}", storeKey, e);
        }
        return null;
    }

    public Map<Long, ShopAddressBo> batchGetShopAddressFromCache(List<Long> shopIds) {
        List<StoreKey> storeKeys = shopIds.stream().map(shopId -> new StoreKey(SHOP_ADDRESS_CATEGORY, shopId)).collect(Collectors.toList());
        try {
            Map<StoreKey, String> cacheResult = redisStoreClient.multiGet(storeKeys);
            if (cacheResult == null) {
                return new HashMap<>();
            }
            Map<Long, ShopAddressBo> result = new HashMap<>(shopIds.size());
            cacheResult.forEach((k, v) -> {
                        ShopAddressBo tmp = Jsons.parse(v, ShopAddressBo.class);
                        result.put(tmp.getShopId(), tmp);
                    }
            );
            return result;
        } catch (Exception e) {
            log.error("redisStoreClient.multiGet error, key:{}", storeKeys, e);
        }
        return new HashMap<>();
    }

    public void setShopAddressToCache(ShopAddressBo shopAddressBo) {
        if (shopAddressBo == null) {
            log.warn("#ShopAddressCacheHelper.setShopAddressToCache#shopAddressBo is null");
            return;
        }
        StoreKey storeKey = new StoreKey(SHOP_ADDRESS_CATEGORY, shopAddressBo.getShopId());
        try {
            Object result = redisStoreClient.set(storeKey, Jsons.writeToString(shopAddressBo));
            if (result == null || Boolean.FALSE.equals(result)) {
                log.error("redisStoreClient.set failed, key:{}", storeKey);
            }
        } catch (Exception e) {
            log.error("redisStoreClient.set error, key:{}", storeKey, e);
        }
    }

    public void deleteShopAddressCache(Long shopId) {
        StoreKey storeKey = new StoreKey(SHOP_ADDRESS_CATEGORY, shopId);
        try {
            Boolean result = redisStoreClient.delete(storeKey);
            if (result == null || Boolean.FALSE.equals(result)) {
                log.info("redisStoreClient.delete failed, key:{}", storeKey);
            }
        } catch (Exception e) {
            log.error("redisStoreClient.delete error, key:{}", storeKey, e);
        }
    }

}
