package com.sankuai.sailortrade.address.server.thrift.impl;

import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftServerPublisher;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.user.request.GetUserAddressSchemaRequest;
import com.sankuai.sailortrade.address.client.user.response.GetUserAddressSchemaResponse;
import com.sankuai.sailortrade.address.client.user.service.UserAddressSchemaThriftService;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.filter.ProviderFilter;
import com.sankuai.sailortrade.address.server.service.UserAddressSchemaService;
import lombok.extern.slf4j.Slf4j;
import org.apache.thrift.TException;

import javax.annotation.Resource;



@ThriftServerPublisher(port = 8411, enableExtendProperty = true, filters = {ProviderFilter.class})
@Slf4j
public class UserAddressSchemaThriftServiceImpl implements UserAddressSchemaThriftService {
    @Resource
    private UserAddressSchemaService userAddressSchemaService;

    // 必须加限流
    @Override
    public BaseResponse<GetUserAddressSchemaResponse> getAllUserAddressSchema(GetUserAddressSchemaRequest request) throws BizException, TException {
        BaseResponse<GetUserAddressSchemaResponse> response = new BaseResponse<>();
        GetUserAddressSchemaResponse userAddressSchemaObject = userAddressSchemaService.getAllUserAddressSchema();
        response.success(userAddressSchemaObject);
        return response;
    }
}
