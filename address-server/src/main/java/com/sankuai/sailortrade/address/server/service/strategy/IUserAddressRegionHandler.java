package com.sankuai.sailortrade.address.server.service.strategy;

import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.exception.BizException;

import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Map;

public interface IUserAddressRegionHandler {
    // 在 gcc+mega 获取地址时解密detailsV2并拼接字段， HK SA 默认实现为空
    void decryptDetailsV2(List<UserAddressBo> userAddressBos);
    // 在 gcc+mega 保存地址时加密detailsV2并按产品要求映射字段， HK SA 默认实现为空
    void encryptDetailsV2(UserAddress userAddress, UserAddressBo userAddressBo) throws GeneralSecurityException;

    void checkPoiDistance(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, String region, Map<String, Integer> paramsChangedDic) throws BizException;

    void checkInputFields(SaveUserAddressBo saveUserAddressBo) throws BizException;
}
