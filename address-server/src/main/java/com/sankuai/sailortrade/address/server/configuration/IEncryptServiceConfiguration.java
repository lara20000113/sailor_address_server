package com.sankuai.sailortrade.address.server.configuration;
import com.sankuai.meituan.i18n.utils.AppKeyUtils;

import com.sankuai.inf.kms.pangolin.api.model.EncryptionRequest;
import com.sankuai.inf.kms.pangolin.api.service.EncryptServiceFactory;
import com.sankuai.inf.kms.pangolin.api.service.IEncryptService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@Configuration
public class IEncryptServiceConfiguration {
    public static final String NAMESPACE = AppKeyUtils.getFromApplicationYml("i18n_appkey_com_sankuai_conch_certify_token");

    // @Bean("addressEncryptService")
    public IEncryptService addressEncryptService() {
        return EncryptServiceFactory.create(EncryptionRequest.Builder.anEncryptionRequest()
                .withNamespace(NAMESPACE)
                .withKeyName("addressEnc").build());
    }

    // @Bean("phoneNoEncryptService")
    public IEncryptService phoneNoEncryptService() {
        return EncryptServiceFactory.create(EncryptionRequest.Builder.anEncryptionRequest()
                .withNamespace(NAMESPACE)
                .withKeyName("phoneNo").build());
    }
}
