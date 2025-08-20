package com.sankuai.sailortrade.address.server.configuration;
import com.sankuai.meituan.i18n.utils.AppKeyUtils;

import com.sankuai.inf.kms.pangolin.api.model.EncryptionRequest;
import com.sankuai.inf.kms.pangolin.api.service.EncryptServiceFactory;
import com.sankuai.inf.kms.pangolin.api.service.IEncryptService;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author : zzd
 * Created on 2023/11/07
 */
@Configuration
public class AddressSensitiveKmsConfig {

    public static final String UNIT_NUMBER_KEY_NAME = "unitNumber";
    public static final String BUILDING_NUMBER_KEY_NAME = "buildingNumber";
    public static final String PHONE_KEY_NAME = "phoneEncrypt";
    public static final String TOKEN_PHONE_KEY_NAME = "tokenPhone";
    public static final String TOKEN_EMAIL_KEY_NAME = "tokenEmail";

    public static final String ADDRESS_DETAIL_KEY_NAME = "addressDetail";

    public static final String DETAILS_V2_KEY_NAME = "structuredDetail";
    private static final String APP_KEY = AppKeyUtils.getFromApplicationYml("i18n_appkey_com_sankuai_sailortrade_address_server");
    private static final String ENCRYPT_APP_KEY = "com.sankuai.tokenization.service.hongkong";

    private Map<String, IEncryptService> iEncryptServiceMap = new HashMap<>();


    @Bean(initMethod = "initKmsConfig", name = "addressSensitiveKms")
    public AddressSensitiveKmsConfig addressSensitiveKms() {
        AddressSensitiveKmsConfig bean = new AddressSensitiveKmsConfig();
        return bean;
    }

    public void initKmsConfig() {
        //buildingNumber的加解密请求
        EncryptionRequest bnRequest = new EncryptionRequest();
        bnRequest.setNamespace(APP_KEY);
        bnRequest.setKeyName(BUILDING_NUMBER_KEY_NAME);
        iEncryptServiceMap.put(BUILDING_NUMBER_KEY_NAME, EncryptServiceFactory.create(bnRequest));

        //unitNumber的加解密请求
        EncryptionRequest unRequest = new EncryptionRequest();
        unRequest.setNamespace(APP_KEY);
        unRequest.setKeyName(UNIT_NUMBER_KEY_NAME);
        iEncryptServiceMap.put(UNIT_NUMBER_KEY_NAME, EncryptServiceFactory.create(unRequest));

        // addressDetail的加解密请求
        EncryptionRequest adRequest = new EncryptionRequest();
        adRequest.setNamespace(APP_KEY);
        adRequest.setKeyName(ADDRESS_DETAIL_KEY_NAME);
        iEncryptServiceMap.put(ADDRESS_DETAIL_KEY_NAME, EncryptServiceFactory.create(adRequest));

        // detailV2的加解密请求
        EncryptionRequest adv2Request = new EncryptionRequest();
        adv2Request.setNamespace(APP_KEY);
        adv2Request.setKeyName(DETAILS_V2_KEY_NAME);
        iEncryptServiceMap.put(DETAILS_V2_KEY_NAME, EncryptServiceFactory.create(adv2Request));

        //phone的加解密请求
        EncryptionRequest phoneRequest = new EncryptionRequest();
        phoneRequest.setNamespace(ENCRYPT_APP_KEY);
        phoneRequest.setKeyName(PHONE_KEY_NAME);
        iEncryptServiceMap.put(PHONE_KEY_NAME, EncryptServiceFactory.create(phoneRequest));


        //Token化涉及的phone和email的解密请求(namespace和keyName是token服务向kms申请的固定值，写死即可)
        IEncryptService phoneEncryptService = EncryptServiceFactory.create(EncryptionRequest.Builder.anEncryptionRequest()
                .withNamespace(ENCRYPT_APP_KEY).withKeyName(PHONE_KEY_NAME).build());
        iEncryptServiceMap.put(TOKEN_PHONE_KEY_NAME,phoneEncryptService);


    }

    //加密
    public String encryptUTF8String(String keyName, String plainText) throws GeneralSecurityException {
        IEncryptService iEncryptService = iEncryptServiceMap.get(keyName);
        if (StringUtils.isEmpty(plainText) || iEncryptService.isCipherData(plainText)) {
            return plainText;
        }
        return iEncryptServiceMap.get(keyName).encryptUTF8String(plainText);
    }

    //解密
    public String decryptUTF8String(String keyName, String cipherText) throws GeneralSecurityException {
        IEncryptService iEncryptService = iEncryptServiceMap.get(keyName);
        if (iEncryptService.isCipherData(cipherText)) {
            return iEncryptServiceMap.get(keyName).decryptUTF8String(cipherText);
        }
        return cipherText;
    }

}
