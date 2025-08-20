package com.sankuai.sailortrade.address.server.thrift.impl;

import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftServerPublisher;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.client.user.request.SnapshotDiffRequest;
import com.sankuai.sailortrade.address.client.user.request.snapshot.QuerySnapshotRequest;
import com.sankuai.sailortrade.address.client.user.service.UserAddressCommonThriftService;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.server.filter.ProviderFilter;
import com.sankuai.sailortrade.address.server.service.UserAddressCommonService;
import com.sankuai.sailortrade.address.server.service.UserAddressSnapshotService;
import lombok.extern.slf4j.Slf4j;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

@ThriftServerPublisher(port = 8411, enableExtendProperty = true, filters = {ProviderFilter.class})
@Slf4j
public class UserAddressCommonThriftServiceImpl implements UserAddressCommonThriftService {

    @Autowired
    private UserAddressCommonService userAddressCommonService;
    @Override
    public BaseResponse<Boolean> snapshotBcpDiff(SnapshotDiffRequest request) throws TException {
        log.info("#UserAddressCommonThriftServiceImpl.snapshotBcpDiff start# request:{}", request);
        BaseResponse<Boolean> response = new BaseResponse<>();
        if (request.getAddressId() <= 0) {
            log.error("#UserAddressCommonThriftServiceImpl.snapShotDiff# addressId invalid");
            response.fail(TRespCodeEnum.PARAM_ERROR, "");
            return response;
        }
        boolean diff = userAddressCommonService.snapshotBcpDiff(request.getAddressId());
        response.success(diff);
        return response;
    }
}
