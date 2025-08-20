package com.sankuai.sailortrade.address.server.cache;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class AddressSquirrelClient {

    @Resource(name = "redisStoreClient")
    private RedisStoreClient redisStoreClient;

    public void set(StoreKey storeKey, String value, int expireInSeconds) {
        redisStoreClient.set(storeKey, value, expireInSeconds);
    }

    public void multiSet(Map<StoreKey, String> map, int expireInSeconds) {
        if(MapUtils.isEmpty(map)){
            return;
        }
        redisStoreClient.multiSet(map, expireInSeconds);
    }

    public String get(StoreKey storeKey) {
        return redisStoreClient.get(storeKey);
    }

    public Map<StoreKey, String> multiGet(List<StoreKey> storeKeys) {
        return redisStoreClient.multiGet(storeKeys);
    }

    public void delete(StoreKey storeKey) {
        redisStoreClient.delete(storeKey);
    }
}
