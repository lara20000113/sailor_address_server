package com.sankuai.sailortrade.address.server.remote;

import com.sankuai.inf.kms.pangolin.api.service.IEncryptService;
import com.sankuai.sailortrade.address.server.utils.ExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@Slf4j
@Service
public class KmsRemoteService {

    // @Resource
    private IEncryptService addressEncryptService;
    // @Resource
    private IEncryptService phoneNoEncryptService;


    /**
     * 根据密文获取地址明文
     */
    public String getAddressByEncrypt(String encrypt) {
        if (StringUtils.isEmpty(encrypt)){
            return "";
        }
        try {
            return addressEncryptService.decryptUTF8String(encrypt);
        } catch (GeneralSecurityException e) {
            log.error("getAddressByEncrypt exception. encrypt={}", encrypt, ExceptionUtil.getStackTrace(e));
            return "";
        }
    }

    /**
     * 根据地址明文获取加密后的密文
     */
    public String getEncryptedAddress(String plainText) {
        if (StringUtils.isBlank(plainText)){
            return "";
        }
        try {
            return addressEncryptService.encryptUTF8String(plainText);
        } catch (GeneralSecurityException e) {
            log.error("getEncryptedAddress exception. plainText={}", plainText, e);
            return "";
        }
    }


    /**
     * 根据密文获取手机号明文
     *
     * @param encrypt 手机号密文
     * @return
     * @throws GeneralSecurityException
     */
    public String getPhoneByEncrypt(String encrypt) {
        if (StringUtils.isEmpty(encrypt)){
            return "";
        }
        try {
            return phoneNoEncryptService.decryptUTF8String(encrypt);
        } catch (GeneralSecurityException e) {
            log.error("getPhoneByEncrypt exception. encrypt={}", encrypt, ExceptionUtil.getStackTrace(e));
            return "";
        }
    }



    /**
     * 根据手机号明文获取加密后的密文
     * @param plainText 手机号明文
     * @return 通过手机号加密出来的密文
     */
    public String getEncryptedPhone(String plainText) {
        if (StringUtils.isBlank(plainText)){
            return "";
        }
        try {
            return phoneNoEncryptService.encryptUTF8String(plainText);
        } catch (GeneralSecurityException e) {
            log.error("getEncryptedPhone exception. plainText={}", plainText, e);
            return "";
        }
    }
}
