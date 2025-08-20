package com.sankuai.sailortrade.address.server.configuration;
import com.sankuai.meituan.i18n.utils.AppKeyUtils;

import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.meituan.xframe.config.annotation.ConfigValue;

import com.dianping.squirrel.client.impl.redis.spring.RedisClientBeanFactory;
import com.meituan.hotel.dlm.model.SquirrelConfigModel;
import com.meituan.hotel.dlm.service.impl.DistributedLockManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CerberusConfig {
    private String appKey = AppKeyUtils.getFromApplicationYml("i18n_appkey_com_sankuai_sailortrade_address_server");

    private String category = "sailor_user_address_cerberus";

    @Autowired
    private RedisStoreClient redisStoreClient;

    @Bean(initMethod = "init", destroyMethod = "destroy")
    public DistributedLockManager distributedLockManager(SquirrelConfigModel squirrelConfigModel) {
        DistributedLockManager distributedLockManager = new DistributedLockManager("squirrel");
        distributedLockManager.setAppKey(appKey);
        distributedLockManager.setSquirrelConfigModel(squirrelConfigModel);
        return distributedLockManager;
    }

    @Bean
    public SquirrelConfigModel squirrelConfigModel() throws Exception {
        SquirrelConfigModel squirrelConfigModel = new SquirrelConfigModel();
        squirrelConfigModel.setRedisStoreClient(redisStoreClient);
        squirrelConfigModel.setCategory(category);
        return squirrelConfigModel;
    }
}
