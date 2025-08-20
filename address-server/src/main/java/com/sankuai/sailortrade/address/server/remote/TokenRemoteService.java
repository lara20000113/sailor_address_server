package com.sankuai.sailortrade.address.server.remote;

import com.meituan.service.inf.tokenization.thrift.*;
import com.meituan.service.inf.tokenization.utils.TokenUtil;
import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftClientProxy;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.enums.TokenPlainType;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: token服务
 * @author: zzd
 * @date: 2023/11/10
 */
@Slf4j
@Service
public class TokenRemoteService {
    private static Long TOKEN_CLIENT_ID = 1566L;
    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_tokenization_service_hongkong}",
            filterByServiceName = true, timeout = 500, isNettyIO = true)
    private TokenizationThriftService.Iface tokenizationThriftService;

    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;

    private final String SUCCESS = "success";


    /**
     * 明文换token
     */
    public String plain2Token(String plain, TokenPlainType tokenPlainType) throws TException {
        //兜底处理（是已经token了，直接返回）
        if (TokenUtil.isValidToken(plain) || StringUtils.isEmpty(plain)) {
            return plain;
        }

        Plain2TokenAndCipherReqTo reqTo = new Plain2TokenAndCipherReqTo();
        reqTo.setClientId(TOKEN_CLIENT_ID);
        reqTo.setPlain(plain);
        reqTo.setPlainType(tokenPlainType.getValue());


        Plain2TokenAndCipherResTo plain2TokenAndCipherResTo = tokenizationThriftService.plain2TokenAndCipher(reqTo);
        if (plain2TokenAndCipherResTo != null && plain2TokenAndCipherResTo.getData() != null &&
                StringUtils.isNotEmpty(plain2TokenAndCipherResTo.getData().getToken())) {
            return plain2TokenAndCipherResTo.getData().getToken();
        }

        return plain;
    }

    public boolean sendData(String token, String data, TokenPlainType tokenPlainType, boolean forceUpdate) {
        if (StringUtils.isEmpty(token) || StringUtils.isEmpty(data)) {
            log.error("sendData param is empty");
            return false;
        }

        ExternalTokenSyncReqTo reqTo = new ExternalTokenSyncReqTo();
        ExternalTokenSyncMessage message = new ExternalTokenSyncMessage();
        message.setToken(token);
        message.setData(data);

        reqTo.setMessage(message);
        reqTo.setPlainType(tokenPlainType.getValue());
        reqTo.setClientId(TOKEN_CLIENT_ID);
        reqTo.setForceUpdate(forceUpdate);
        try {
            PushTokenResTo pushTokenResTo = tokenizationThriftService.pushExternalToken(reqTo);
            if (Objects.equals(SUCCESS, pushTokenResTo.getStatus())) {
                return true;
            } else {
                log.error("sendData fail, code:{}, message:{}",
                        pushTokenResTo.getError().getCode(), pushTokenResTo.getError().getMessage());
            }
        } catch (Exception e) {
            log.error("sendData exception", e);
        }
        return false;
    }

    /**
     * token换明文
     */
    public String token2Plain(String token, TokenPlainType tokenPlainType) {
        //兜底处理(非token数据直接返回)
        if (!TokenUtil.isValidToken(token)) {
            return token;
        }
        Token2CipherReqTo reqTo = new Token2CipherReqTo();
        reqTo.setClientId(TOKEN_CLIENT_ID);
        reqTo.setToken(token);
        reqTo.setPlainType(tokenPlainType.getValue());

        try {
            Token2CipherResTo token2CipherResTo = tokenizationThriftService.token2Cipher(reqTo);
            if (token2CipherResTo != null && token2CipherResTo.getData() != null &&
                    StringUtils.isNotEmpty(token2CipherResTo.getData().getCipher())) {
                String cipher = token2CipherResTo.getData().getCipher();
                if (TokenPlainType.PHONE.equals(tokenPlainType)) {
                    return addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.TOKEN_PHONE_KEY_NAME, cipher);
                } else if (TokenPlainType.EMAIL.equals(tokenPlainType)) {
                    return addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.TOKEN_EMAIL_KEY_NAME, cipher);
                } else {
                    return cipher;
                }
            }
        } catch (Exception exception) {
            log.error(exception.getMessage(), exception);
        }
        return null;
    }

    public String fetchData(String token, TokenPlainType tokenPlainType) {
        if (StringUtils.isEmpty(token)) {
            log.error("fetchData invalid token");
            return null;
        }
        try {
            Token2CipherReqTo reqTo = new Token2CipherReqTo();
            reqTo.setToken(token);
            reqTo.setClientId(TOKEN_CLIENT_ID);
            reqTo.setPlainType(tokenPlainType.getValue());

            Token2CipherResTo token2CipherResTo = tokenizationThriftService.token2Cipher(reqTo);

            if (Objects.equals(SUCCESS, token2CipherResTo.getStatus())) {
                return token2CipherResTo.getData().getCipher();
            } else {
                log.error("fetchData fail, code:{}, message:{}",
                        token2CipherResTo.getError().getCode(), token2CipherResTo.getError().getMessage());
            }
        } catch (Exception e) {
            log.error("fetchData error", e);
        }
        return null;
    }

    public List<String> batchFetchData(List<String> tokens, TokenPlainType tokenPlainType) {
        if (CollectionUtils.isEmpty(tokens) || tokens.stream().anyMatch(StringUtils::isEmpty)) {
            log.error("fetchData invalid token");
            return Collections.emptyList();
        }

        try {
            BatchToken2CipherReqTo reqTo = new BatchToken2CipherReqTo();
            reqTo.setClientId(TOKEN_CLIENT_ID);
            reqTo.setTokenList(tokens);
            reqTo.setPlainType(tokenPlainType.getValue());
            BatchToken2CipherResTo batchToken2CipherResTo = tokenizationThriftService.batchToken2Cipher(reqTo);
            if (Objects.equals(SUCCESS, batchToken2CipherResTo.getStatus())) {
                if (MapUtils.isNotEmpty(batchToken2CipherResTo.getFailMap())) {
                    log.error("batchFetchData partial fail, failMap: {}",
                            Jsons.writeToString(batchToken2CipherResTo.getFailMap()));
                }
                return batchToken2CipherResTo.getSuccessMap()
                        .values()
                        .stream()
                        .map(String::valueOf)
                        .collect(Collectors.toList());
            } else {
                log.error("batchFetchData fail, failMap: {}", Jsons.writeToString(batchToken2CipherResTo.getFailMap()));
            }
        } catch (Exception e) {
            log.error("batchFetchData error", e);
        }
        return Collections.emptyList();
    }
}
