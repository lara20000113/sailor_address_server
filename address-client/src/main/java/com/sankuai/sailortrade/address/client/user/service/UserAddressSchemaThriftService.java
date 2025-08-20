package com.sankuai.sailortrade.address.client.user.service;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.meituan.servicecatalog.api.annotations.ExceptionDoc;
import com.meituan.servicecatalog.api.annotations.InterfaceDoc;
import com.meituan.servicecatalog.api.annotations.MethodDoc;
import com.meituan.servicecatalog.api.annotations.ParamDoc;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.user.request.GetUserAddressSchemaRequest;
import com.sankuai.sailortrade.address.client.user.response.GetUserAddressSchemaResponse;
import org.apache.thrift.TException;

import java.util.Map;

@InterfaceDoc(
        displayName = "结构化地址shcema相关接口",
        type = "octo.thrift.annotation",
        description = "结构化地址shcema的增删改查",
        scenarios = "C端用户结构化地址"
)
@ThriftService
public interface UserAddressSchemaThriftService {
    @MethodDoc(
            displayName = "根据region和结构化地址类型获取地址数据schema",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "",
                            description = ""
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetUserAddressSchemaResponse> getAllUserAddressSchema(GetUserAddressSchemaRequest request) throws TException;
}
