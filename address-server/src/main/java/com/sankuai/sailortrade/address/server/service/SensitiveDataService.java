package com.sankuai.sailortrade.address.server.service;

import com.alibaba.fastjson.JSON;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressExample;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.constant.ThreadPoolConstant;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.enums.TokenPlainType;
import com.sankuai.sailortrade.address.server.mcc.GraySwitchConfig;
import com.sankuai.sailortrade.address.server.pojo.SensitiveTokenDataFixReq;
import com.sankuai.sailortrade.address.server.remote.TokenRemoteService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.List;

/**
 * @description: 敏感信息处理服务
 * @author: zzd
 * @date: 2023/11/20
 */
@Service
@Slf4j
public class SensitiveDataService {
    @Resource
    private UserAddressMapper userAddressMapper;
    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;
    @Autowired
    private TokenRemoteService tokenRemoteService;

    //地址表敏感信息写处理
    public void sensitiveDataWriteHandle(UserAddress userAddress) {
        try {
            //新脱敏字段写控制
            String unitNumberEncrypt = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, userAddress.getUnitNumber());
            String buildingNumberEncrypt = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, userAddress.getBuildingNumber());
            String phoneToken = userAddress.getPhone();
            try {
                phoneToken = tokenRemoteService.plain2Token(userAddress.getPhone(), TokenPlainType.PHONE);
            } catch (Exception e) {
                log.error("地址表敏感信息写处理 token化异常， userAddress={}", JSON.toJSONString(userAddress), e);
                //针对更新订单的情况进行敏感信息修复，创建订单没有id，明文存储
                if (LionKeyEnum.SUPPORT_SENSITIVE_TOKEN_FIX.getBooleanValue() && userAddress.getId() != null && userAddress.getId() > 0) {
                    SensitiveTokenDataFixReq req = new SensitiveTokenDataFixReq();
                    req.setRetryTime(1);
                    req.setAddressId(userAddress.getId());
                    ThreadPoolConstant.SENSITIVE_TOKEN_DATA_FIX.execute(() -> sensitiveDataFix(req));
                }
            }
            String phoneEncrypt = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, userAddress.getPhone());
            String addressDetail = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, userAddress.getAddressDetail());
            userAddress.setUnitNumberEncrypt(unitNumberEncrypt);
            userAddress.setBuildingNumberEncrypt(buildingNumberEncrypt);
            userAddress.setPhoneToken(phoneToken);
            userAddress.setPhoneEncrypt(phoneEncrypt);
            userAddress.setAddressDetail(addressDetail);

            setAddressLocationEncrypt(userAddress);

        } catch (Exception e) {
            log.error("地址表敏感信息写处理异常， userAddress={}", JSON.toJSONString(userAddress), e);
        }
        //敏感信息明文停写控制
        userAddress.setUnitNumber(null);
        userAddress.setBuildingNumber(null);
        userAddress.setPhone(null);

        // address_location明文停写灰度控制
        if (GraySwitchConfig.STOP_WRITING_ADDRESS_LOCATION_SENSITIVE_FIELDS.canShowNewBizEntryByThousand(userAddress.getUserId())) {
            userAddress.setAddressLocation(null);
        }
    }

    //地址表敏感信息读取处理
    public void sensitiveDataReadHandle(UserAddress userAddress) {
        if (userAddress == null) {
            return;
        }
        //敏感信息明文字段通过新脱敏字段转换控制
        try {
            String unitNumber = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, userAddress.getUnitNumberEncrypt());
            String buildingNumber = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, userAddress.getBuildingNumberEncrypt());
            String phone = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, userAddress.getPhoneEncrypt());
            String addressDetail = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, userAddress.getAddressDetail());
            //敏感信息密文转换与明文比对,停写的不比对
            if (!GraySwitchConfig.STOP_WRITING_SENSITIVE_FIELDS.canShowNewBizEntryByThousand(userAddress.getUserId())) {
                if (!StringUtils.equals(buildingNumber, userAddress.getBuildingNumber()) ||
                        !StringUtils.equals(unitNumber, userAddress.getUnitNumber()) ||
                        !StringUtils.equals(phone, userAddress.getPhone())) {
                    //比对不一致则接口暴露字段仍然使用明文，打印错误日志人工介入
                    log.error("sensitiveDataReadHandle 读转换比对不一致,userAddress:{}", JSON.toJSONString(userAddress));
                    return;
                }
            }
            if (StringUtils.isNotEmpty(unitNumber)) {
                userAddress.setUnitNumber(unitNumber);
            }
            if (StringUtils.isNotEmpty(buildingNumber)) {
                userAddress.setBuildingNumber(buildingNumber);
            }
            if (StringUtils.isNotEmpty(phone)) {
                userAddress.setPhone(phone);
            }
            if (StringUtils.isNotEmpty(addressDetail)) {
                userAddress.setAddressDetail(addressDetail);
            }

            if (GraySwitchConfig.SUPPORT_ADDRESS_LOCATION_READ_BY_CIPHER_TEXT.canShowNewBizEntryByThousand(userAddress.getUserId())) {
                if(StringUtils.isNotEmpty(userAddress.getAddressLocationEncrypt())){
                    String addressLocation = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, userAddress.getAddressLocationEncrypt());
                    userAddress.setAddressLocation(addressLocation);
                }
                // 明文通过密文转换后返回（去掉if条件的判断，后续需要删除明文字段）
                userAddress.setUnitNumber(unitNumber);
                userAddress.setBuildingNumber(buildingNumber);
                userAddress.setPhone(phone);
                userAddress.setAddressDetail(addressDetail);
            }

        } catch (GeneralSecurityException e) {
            log.error("地址表敏感信息读处理异常， userAddress={}", JSON.toJSONString(userAddress), e);
        }

        //敏感信息老明文字段展示控制
        if (!LionKeyEnum.SENSITIVE_OUTPUT_PROVIDE_SWITCH.getBooleanValue()) {
            userAddress.setPhone(null);
            userAddress.setUnitNumber(null);
            userAddress.setBuildingNumber(null);
        }


    }

    //地址表敏感信息读取处理(批量)
    public void sensitiveDataReadHandle(List<UserAddress> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (UserAddress userAddress : list) {
            sensitiveDataReadHandle(userAddress);
        }

    }

    //敏感信息修复
    public void sensitiveDataFix(SensitiveTokenDataFixReq req) {
        if (req.getRetryTime() > 3) {
            return;
        }
        try {
            //延时处理效果，防止与敏感信息处理的业务流程并发
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            log.error("sensitiveDataFix  token化异常，InterruptedException", e);
        }
        long addressId = req.getAddressId();
        UserAddress userAddress = userAddressMapper.selectByPrimaryKey(addressId);
        if (userAddress == null) {
            return;
        }
        try {
            String phoneToken = tokenRemoteService.plain2Token(userAddress.getPhone(), TokenPlainType.PHONE);
            UserAddressExample example = new UserAddressExample();
            example.createCriteria().andIdEqualTo(req.getAddressId()).andPhoneEqualTo(userAddress.getPhoneToken());
            UserAddress update = new UserAddress();
            update.setUtime(Instant.now().toEpochMilli());
            update.setPhoneToken(phoneToken);
            userAddressMapper.updateByExampleSelective(update, example);
        } catch (Exception e) {
            log.error("sensitiveDataFix  token化异常， SensitiveTokenDataFixReq={}", JSON.toJSONString(req), e);
            //retry  标记addressId，对数据做脱敏处理，最长尝试次数3
            SensitiveTokenDataFixReq retryReq = new SensitiveTokenDataFixReq();
            retryReq.setRetryTime(req.getRetryTime() + 1);
            retryReq.setAddressId(userAddress.getId());
            ThreadPoolConstant.SENSITIVE_TOKEN_DATA_FIX.execute(() -> sensitiveDataFix(retryReq));
        }
    }

    private void setAddressLocationEncrypt(UserAddress userAddress) {
        if (StringUtils.isBlank(userAddress.getAddressSnapshotCode())) {
            return;
        }
        try {
            String addressLocationEncrypt = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, userAddress.getAddressLocation());
            userAddress.setAddressLocationEncrypt(addressLocationEncrypt);
        } catch (Exception e) {
            log.error("#SensitiveDataService.setAnonyInfo# error, userAddress:{}", userAddress, e);
        }
    }
}
