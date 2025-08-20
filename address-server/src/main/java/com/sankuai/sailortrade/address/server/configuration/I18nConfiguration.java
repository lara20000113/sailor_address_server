package com.sankuai.sailortrade.address.server.configuration;

import com.dianping.lion.Environment;
import com.sankuai.meituan.i18n.I18n;
import com.sankuai.meituan.i18n.client.I18nClient;
import com.sankuai.meituan.i18n.enums.I18nEnv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;

/**
 * @author : panzm
 * 文案获取 https://km.sankuai.com/collabpage/1457081160
 * Created on 2023/1/9
 */
@Configuration
public class I18nConfiguration {

    @Resource
    private I18nProperties i18nProperties;

    // @Bean("i18nClient")
    public I18nClient i18nClient() {
        return I18n.newClient(i18nProperties.getProjectId(),
                i18nProperties.getNamespaceId(),
                i18nProperties.getApiKey(),
                Environment.isOnlineEnv() ? I18nEnv.Product : I18nEnv.Test);
    }
}
