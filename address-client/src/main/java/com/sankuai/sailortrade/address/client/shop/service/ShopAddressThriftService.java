package com.sankuai.sailortrade.address.client.shop.service;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.meituan.servicecatalog.api.annotations.InterfaceDoc;
import com.meituan.servicecatalog.api.annotations.MethodDoc;
import com.meituan.servicecatalog.api.annotations.ParamDoc;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.shop.request.BatchGetShopAddressRequest;
import com.sankuai.sailortrade.address.client.shop.request.GetShopAddressFromMasterRequest;
import com.sankuai.sailortrade.address.client.shop.request.GetShopIdListByPointRequest;
import com.sankuai.sailortrade.address.client.shop.request.SaveOrUpdateShopAddressRequest;
import com.sankuai.sailortrade.address.client.shop.request.GetShopAddressRequest;
import com.sankuai.sailortrade.address.client.shop.response.BatchGetShopAddressResponse;
import com.sankuai.sailortrade.address.client.shop.response.GetShopAddressResponse;
import com.sankuai.sailortrade.address.client.shop.response.GetShopIdListByPointResponse;
import org.apache.thrift.TException;

/**
 * @author : panzm
 * Created on 2023/1/3
 */
@InterfaceDoc(
        displayName = "门店地址相关接口",
        type = "octo.thrift.annotation",
        description = "门店地址的增删改查",
        scenarios = "B端门店地址"
)
@ThriftService
public interface ShopAddressThriftService {

    @ThriftMethod
    BaseResponse<GetShopAddressResponse> getShopAddress(GetShopAddressRequest request) throws TException;

    @ThriftMethod
    BaseResponse<GetShopAddressResponse> getShopAddressFromMaster(GetShopAddressFromMasterRequest request) throws TException;

    @ThriftMethod
    BaseResponse<BatchGetShopAddressResponse> batchGetShopAddress(BatchGetShopAddressRequest request) throws TException;


    @MethodDoc(
            displayName = "保存或更新地址",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "新增地址入参"
                    )},
            returnValueDescription = "返回结果"
    )
    @ThriftMethod
    BaseResponse<String> saveOrUpdateShopAddress(SaveOrUpdateShopAddressRequest request) throws TException;

    @MethodDoc(
            displayName = "获取管控区域门店",
            description = "",
            parameters = {
                    @ParamDoc(
                            name = "getShopAddressByPoint",
                            description = "获取管控区域门店入参"
                    )},
            returnValueDescription = "返回结果"
    )
    @ThriftMethod
    BaseResponse<GetShopIdListByPointResponse> getShopAddressByPoint(GetShopIdListByPointRequest request) throws TException;

}
