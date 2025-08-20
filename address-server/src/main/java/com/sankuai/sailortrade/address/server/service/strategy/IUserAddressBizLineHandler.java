package com.sankuai.sailortrade.address.server.service.strategy;

import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.service.strategy.param.LbsFilterParams;
import org.apache.thrift.TException;

import java.util.List;
import java.util.Set;

public interface IUserAddressBizLineHandler {
    List<UserAddressBo> specificSortUserAddress(List<UserAddress> userAddressBos, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource, Long poiId, Integer labelIconVersion) throws TException;

    //SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressWithSnapshotV2(SaveUserAddressBo saveUserAddressBo) throws TException;


    // 分bizLine进行特殊校验
    void specificSaveCheck(SaveUserAddressBo saveUserAddressBo, UserAddressBo userAddressBo, int operateType) throws BizException, TException;

    // 调用lbs过滤出不在服务或者配送范围地址
    Set<Long> specificLbsFilter(LbsFilterParams params) throws TException;

    // 分bizLine生成用于存储的Po
    //UserAddress buildUserAddressPo(SaveOrUpdateUserAddressRequest request, UserAddress inputUserAddress, UserAddress existUserAddressInDB, UserAddressBo userAddressBo, int saveScene) throws TException;
}
