package com.sankuai.sailortrade.address.server.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author : panzm
 * Created on 2023/1/9
 */
@ConfigurationProperties(prefix = "i18n")
@Configuration
@Data
public class I18nProperties {
    private String projectId;
    private String namespaceId;
    private String apiKey;
}
