package com.sankuai.sailortrade.address.server.service.strategy.impl;

import com.sankuai.meituan.i18n.enums.BizLineEnum;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.constant.UserAddressConstant;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.dao.UserAddressSnapshotDao;
import com.sankuai.sailortrade.address.server.enums.AddressOperateType;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.ContentSecurityRemoteService;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressServiceImpl;
import com.sankuai.sailortrade.address.server.service.strategy.IUserAddressBizLineHandler;
import com.sankuai.sailortrade.address.server.service.strategy.param.LbsFilterParams;
import com.sankuai.sailortrade.address.server.thrift.impl.UserAddressThriftServiceImpl;
import com.sankuai.sailortrade.address.server.validator.SaveOrUpdateUserAddressValidator;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.google.common.base.Preconditions.checkArgument;

@Primary
@Slf4j
@Component
public class DefaultUserAddressBizLineHandler implements IUserAddressBizLineHandler {
    @Autowired
    private UserAddressDao userAddressDao;
    @Resource
    private UserAddressSnapshotDao userAddressSnapshotDao;
    @Autowired
    private ContentSecurityRemoteService contentSecurityRemoteService;
    @Autowired
    private LbsRemoteService lbsRemoteService;
    @Autowired
    private ConfigClient configClient;
    @Autowired
    private UserAddressServiceImpl userAddressService;
    @Autowired
    private UserAddressThriftServiceImpl userAddressThriftService;

    @Override
    public List<UserAddressBo> specificSortUserAddress(List<UserAddress> userAddresses, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource, Long poiId, Integer labelIconVersion) throws TException {
        return null;
    }


    public void commonCheckParam(SaveOrUpdateUserAddressRequest request) throws BizException {
        //去掉手机号首位0
        userAddressThriftService.preSaveAddress(request.getUserAddress());
        // 通用参数校验
        SaveOrUpdateUserAddressValidator.validateArgument(request, configClient.isCheckPhoneDegrade());

        UserAddressDto userAddress = request.getUserAddress();
        // 交餐备注外场景 contact name 为 null 校验
        if (!Objects.equals(request.getSaveScene(), UserAddressConstant.SAVE_EXTRA_REMAKR_SCENE)) {
            checkArgument(Objects.nonNull(request.getUserAddress().getName()), "contact name is null, app version: ", ApiContextHelper.getCommonParam().getAppVersion());
            // bizLine校验
            checkArgument(Objects.nonNull(request.getBizLine()), "bizLine is null");
            if (!request.getBizLine().equals(BizLineEnum.KFOOD.getCode()) && !request.getBizLine().equals(BizLineEnum.KEEMART.getCode())){
                throw new IllegalArgumentException("Invalid bizLine: " + request.getBizLine());
            }
            // 校验structType
            checkArgument(configClient.structTypeList.contains(String.valueOf(userAddress.getStructType())), "structType is invalid");
        }


        // addressId校验
        if (request.getOperateType() == 2) {
            checkArgument(userAddress.getAddressId() > 0, "invalid addressId");
        }
        // userId 校验
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        checkArgument(commonParam.getUserId() > 0, "no uid param");
        // region 校验
        checkArgument(StringUtils.isNotBlank(commonParam.getRegion()), "no region param");
        // 校验传入region是否合法
        checkArgument(
                configClient.regionsOfHKSA.contains(commonParam.getRegion()) ||
                        configClient.regionsOfGccMega.contains(commonParam.getRegion()),
                "Invalid region: %s", commonParam.getRegion()
        );
    }

    @Override
    public void specificSaveCheck(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, int operateType) throws BizException, TException {

    }

    public void commonSaveCheck(SaveOrUpdateUserAddressRequest request, UserAddress existUserAddressInDB, UserAddressBo userAddressBo, int operateType) throws BizException{
        // 检查operateType是否传入正确
        if (Objects.equals(request.getOperateType(), AddressOperateType.SAVE.getOperateType()) && existUserAddressInDB != null) {
            throw new IllegalArgumentException("address exists, save type invalid");
        }
        if (Objects.equals(request.getOperateType(), AddressOperateType.UPDATE.getOperateType()) && existUserAddressInDB == null) {
            throw new IllegalArgumentException("address not exists, update type invalid");
        }

        // 检查地址数量限制
        userAddressService.checkAddressCountLimit(userAddressBo, operateType);

        // 内容安全检查
        userAddressService.checkContentSecurity(userAddressBo, ApiContextHelper.getCommonParam().getRegion());
    }

    @Override
    public Set<Long> specificLbsFilter(LbsFilterParams params) throws TException {
        return null;
    }
}
