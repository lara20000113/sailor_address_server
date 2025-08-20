package com.sankuai.sailortrade.address.server.thrift.impl;

import com.meituan.service.mobile.mtthrift.util.ClientInfoUtil;
import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftServerPublisher;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.client.user.request.snapshot.BatchQuerySnapshotRequest;
import com.sankuai.sailortrade.address.client.user.request.snapshot.QuerySnapshotRequest;
import com.sankuai.sailortrade.address.client.user.response.snapshot.UserAddressSnapshotDto;
import com.sankuai.sailortrade.address.client.user.service.UserAddressSnapshotThriftService;
import com.sankuai.sailortrade.address.server.filter.ProviderFilter;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.service.UserAddressSnapshotService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@ThriftServerPublisher(port = 8411, enableExtendProperty = true, filters = {ProviderFilter.class})
@Slf4j
public class UserAddressSnapshotThriftServiceImpl implements UserAddressSnapshotThriftService {

    @Autowired
    private UserAddressSnapshotService userAddressSnapshotService;

    @Autowired
    private ConfigClient configClient;

    @Override
    public BaseResponse<UserAddressSnapshotDto> getUserAddressSnapshot(QuerySnapshotRequest request) throws TException {
        BaseResponse<UserAddressSnapshotDto> response = new BaseResponse<>();
        String clientAppkey = ClientInfoUtil.getClientAppKey();
        log.info("call getUserAddressSnapshot clientAppkey:{}", clientAppkey);
        if (StringUtils.isBlank(request.getAddressSnapshotCode())) {
            log.error("#UserAddressSnapshotThriftServiceImpl.getUserAddressSnapshot# addressSnapshotCode invalid");
            response.fail(TRespCodeEnum.PARAM_ERROR, "");
            return response;
        }
        UserAddressSnapshotDto addressSnapshotDto = userAddressSnapshotService.getBySnapshotCode(request.getAddressSnapshotCode());
        response.success(addressSnapshotDto);
        return response;
    }

    @Override
    public BaseResponse<UserAddressSnapshotDto> getUserAddressSnapshotFromTokenService(QuerySnapshotRequest request) throws TException {
        BaseResponse<UserAddressSnapshotDto> response = new BaseResponse<>();
        if (StringUtils.isBlank(request.getAddressSnapshotCode())) {
            log.error("#UserAddressSnapshotThriftServiceImpl.getUserAddressSnapshotFromTokenService# addressSnapshotCode invalid");
            response.fail(TRespCodeEnum.PARAM_ERROR, "");
            return response;
        }
        UserAddressSnapshotDto addressSnapshotDto = userAddressSnapshotService.getBySnapshotCodeFromTokenService(request.getAddressSnapshotCode());
        response.success(addressSnapshotDto);
        return response;
    }

    @Override
    public BaseResponse<List<UserAddressSnapshotDto>> batchGetUserAddressSnapshot(BatchQuerySnapshotRequest request) throws TException {
        BaseResponse<List<UserAddressSnapshotDto>> response = new BaseResponse<>();
        if (CollectionUtils.isEmpty(request.getAddressSnapshotCodes())) {
            log.error("#UserAddressSnapshotThriftServiceImpl.batchGetUserAddressSnapshot# addressSnapshotCodes empty");
            response.fail(TRespCodeEnum.PARAM_ERROR, "");
            return response;
        }
        if (request.getAddressSnapshotCodes().size() > configClient.getBatchSnapshotQuerySize()) {
            log.error("#UserAddressSnapshotThriftServiceImpl.batchGetUserAddressSnapshot# addressSnapshotCodes size over limit");
            response.fail(TRespCodeEnum.PARAM_ERROR, "");
            return response;
        }
        List<UserAddressSnapshotDto> addressSnapshotDtoList = userAddressSnapshotService.batchGetBySnapshotCode(request.getAddressSnapshotCodes());
        response.success(addressSnapshotDtoList);
        return response;
    }

    @Override
    public BaseResponse<List<UserAddressSnapshotDto>> batchGetUserAddressSnapshotFromTokenService(BatchQuerySnapshotRequest request) throws TException {
        BaseResponse<List<UserAddressSnapshotDto>> response = new BaseResponse<>();
        if (CollectionUtils.isEmpty(request.getAddressSnapshotCodes())) {
            log.error("#UserAddressSnapshotThriftServiceImpl.batchGetUserAddressSnapshoFromTokenServicet# addressSnapshotCodes empty");
            response.fail(TRespCodeEnum.PARAM_ERROR, "");
            return response;
        }
        if (request.getAddressSnapshotCodes().size() > configClient.getBatchSnapshotQuerySize()) {
            log.error("#UserAddressSnapshotThriftServiceImpl.batchGetUserAddressSnapshotFromTokenService# addressSnapshotCodes size over limit");
            response.fail(TRespCodeEnum.PARAM_ERROR, "");
            return response;
        }
        List<UserAddressSnapshotDto> addressSnapshotDtoList = userAddressSnapshotService.batchGetBySnapshotCodeFromTokenService(request.getAddressSnapshotCodes());
        response.success(addressSnapshotDtoList);
        return response;
    }
}
