package com.sankuai.sailortrade.address.server.configuration;

import com.dianping.lion.Environment;
import com.dianping.lion.client.ConfigRepository;
import com.dianping.lion.client.Lion;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.dianping.squirrel.client.impl.redis.spring.RedisClientBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author : panzm
 * Created on 2023/1/17
 */
@Configuration
public class SquirrelConfiguration {


    interface SquirrelConfigKeys {
        String readTimeout = "squirrel.readTimeout";
        String connTimeout = "squirrel.connTimeout";
        String routerType = "squirrel.routerType";
        String poolMaxIdle = "squirrel.poolMaxIdle";
        String poolMaxTotal = "squirrel.poolMaxTotal";
        String poolWaitMillis = "squirrel.poolWaitMillis";
        String poolMinIdle = "squirrel.poolMinIdle";
        String multiCoreSize = "squirrel.multiCoreSize";
        String multiMaxSize = "squirrel.multiMaxSize";
        String multiQueueSize = "squirrel.multiQueueSize";
    }

    @Bean
    @ConditionalOnProperty(name = "redis.enabled", havingValue = "true", matchIfMissing = true)
    RedisStoreClient redisStoreClient() throws Exception {
        ConfigRepository configRepository = Lion.getConfigRepository();

        RedisClientBeanFactory factory = new RedisClientBeanFactory();
        factory.setClusterName(configRepository.get("squirrel_cluster", "redis-sailor-userinfo-hk_product"));

        factory.setReadTimeout(configRepository.getIntValue(SquirrelConfigKeys.readTimeout, 50));
        factory.setConnTimeout(configRepository.getIntValue(SquirrelConfigKeys.connTimeout, 100));
        factory.setRouterType(configRepository.get(SquirrelConfigKeys.routerType, "master-slave"));

        factory.setPoolMaxIdle(configRepository.getIntValue(SquirrelConfigKeys.poolMaxIdle, 30));
        factory.setPoolMaxTotal(configRepository.getIntValue(SquirrelConfigKeys.poolMaxTotal, 50));
        factory.setPoolWaitMillis(configRepository.getIntValue(SquirrelConfigKeys.poolWaitMillis, 20));
        factory.setPoolMinIdle(configRepository.getIntValue(SquirrelConfigKeys.poolMinIdle, 3));


        factory.setMultiCoreSize(configRepository.getIntValue(SquirrelConfigKeys.multiCoreSize, 32));
        factory.setMultiMaxSize(configRepository.getIntValue(SquirrelConfigKeys.multiMaxSize, 64));
        factory.setMultiQueueSize(configRepository.getIntValue(SquirrelConfigKeys.multiQueueSize, 1000));

        return factory.getObject();
    }
}
