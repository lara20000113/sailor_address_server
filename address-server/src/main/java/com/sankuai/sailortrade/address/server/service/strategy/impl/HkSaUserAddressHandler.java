package com.sankuai.sailortrade.address.server.service.strategy.impl;

import com.alibaba.fastjson.JSON;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsSearchFirstAddressView;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCommonResponse;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressServiceImpl;
import com.sankuai.sailortrade.address.server.service.strategy.IUserAddressRegionHandler;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service("HkSaUserAddressHandler")
@Slf4j
public class HkSaUserAddressHandler extends DefaultUserAddressRegionHandler {
    @Autowired
    @Lazy
    private UserAddressServiceImpl userAddressService;
    @Override
    public void decryptDetailsV2(List<UserAddressBo> userAddressBos) {

    }

    @Override
    public void encryptDetailsV2(UserAddress userAddress, UserAddressBo userAddressBo) {

    }

    @Override
    public void checkPoiDistance(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, String region, Map<String, Integer> paramsChangedDic) throws BizException {
        userAddressService.checkPoiDistance(saveUserAddressBo, userAddressBo, region);
    }

    @Override
    public void checkInputFields(SaveUserAddressBo saveUserAddressBo) throws BizException {

    }
}
