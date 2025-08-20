package com.sankuai.sailortrade.address.server.service.strategy.impl;

import com.google.common.collect.Maps;
import com.sankuai.meituan.i18n.client.TemplateParams;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsAddressSearchPois;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsSearchFirstAddressView;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCommonResponse;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.client.user.response.SaveOrUpdateUserAddressResponse;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.converter.UserAddressCheckDistanceConverter;
import com.sankuai.sailortrade.address.server.enums.I18nEnum;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressServiceImpl;
import com.sankuai.sailortrade.address.server.service.strategy.IUserAddressRegionHandler;
import com.sankuai.sailortrade.address.server.utils.CatConstant;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Map;

@Primary
@Slf4j
@Component
public class DefaultUserAddressRegionHandler implements IUserAddressRegionHandler {
    @Override
    public void decryptDetailsV2(List<UserAddressBo> userAddressBos) {

    }

    @Override
    public void encryptDetailsV2(UserAddress userAddress, UserAddressBo userAddressBo) throws GeneralSecurityException {

    }

    @Override
    public void checkPoiDistance(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, String region, Map<String, Integer> paramsChangedDic) throws BizException {

    }

    @Override
    public void checkInputFields(SaveUserAddressBo saveUserAddressBo) throws BizException {

    }
}
