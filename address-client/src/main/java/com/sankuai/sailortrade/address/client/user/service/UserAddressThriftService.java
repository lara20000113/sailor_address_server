package com.sankuai.sailortrade.address.client.user.service;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.meituan.servicecatalog.api.annotations.ExceptionDoc;
import com.meituan.servicecatalog.api.annotations.InterfaceDoc;
import com.meituan.servicecatalog.api.annotations.MethodDoc;
import com.meituan.servicecatalog.api.annotations.ParamDoc;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.user.dto.NamePhoneItem;
import com.sankuai.sailortrade.address.client.user.request.*;
import com.sankuai.sailortrade.address.client.user.response.*;
import org.apache.thrift.TException;

import java.security.GeneralSecurityException;
import java.util.List;

/**
 * @author : panzm
 * Created on 2022/12/30
 */
@InterfaceDoc(
        displayName = "用户收货地址相关接口",
        type = "octo.thrift.annotation",
        description = "用户收货地址的增删改查",
        scenarios = "C端用户地址"
)
@ThriftService
public interface UserAddressThriftService {
    @MethodDoc(
            displayName = "送达地址浮层",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetAddressPopUpDataResponse> getAddressPopUpData(GetAddressPopUpDataRequest request) throws TException;

    @MethodDoc(
            displayName = "送达地址浮层",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetAddressPopUpDataResponse> getAddressPopUpData2(GetAddressPopUpDataRequest request) throws TException;

    @MethodDoc(
            displayName = "获取用户定位位置多少米内的最近一个地址",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "请求参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetUserAddressInDistanceResponse> getUserAddressInDistance(GetUserAddressInDistanceRequest request) throws TException;

    @MethodDoc(
            displayName = "首页定位使用 判断用户定位是否在服务范围，如果在 也返回对应的PoiName 和 Address",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetNearbyShopResponse> getNearbyShop(GetNearbyShopRequest request) throws TException;

    @MethodDoc(
            displayName = "判断用户定位是否在服务范围",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "请求参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<JudgeServiceAreaResponse> judgeServiceArea(JudgeServiceAreaRequest request) throws TException;

    @MethodDoc(
            displayName = "新增地址",
            description = "在下单、修改订单地址等场景包含新添加地址与商家配送范围的距离判断",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "新增地址入参"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<SaveOrUpdateUserAddressResponse> saveOrUpdateUserAddress(SaveOrUpdateUserAddressRequest request) throws TException;

    @MethodDoc(
            displayName = "新增地址",
            description = "在下单、修改订单地址等场景包含新添加地址与商家配送范围的距离判断",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "新增地址入参"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<SaveOrUpdateUserAddressResponse> saveOrUpdateUserAddressV2(SaveOrUpdateUserAddressRequest request) throws TException, GeneralSecurityException;

    @ThriftMethod
    BaseResponse<String> deleteUserAddress(DeleteUserAddressRequest request) throws TException;

    @MethodDoc(
            displayName = "根据userid + 地址id获取地址",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "获取地址参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetUserAddressResponse> getUserAddress(GetUserAddressRequest request) throws TException, GeneralSecurityException;

    @MethodDoc(
            displayName = "根据userid + 地址id获取地址",
            description = "不返回明文",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetUserAddressResponse> getUserAddressV2(GetUserAddressRequest request) throws TException, GeneralSecurityException;

    @MethodDoc(
            displayName = "获取userid下的所有地址",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "请求参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetAllAddressInUserResponse> getAllAddressInUser(GetAllAddressInUserRequest request) throws TException;

    @MethodDoc(
            displayName = "根据bizline(keemart/kfood)获取userid下的所有地址",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "请求参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetAllAddressInUserResponse> getAllAddressInUserV2(GetAllAddressInUserRequestV2 request) throws TException;

    @MethodDoc(
            displayName = "提单页的推荐地址，不直接给前端使用，而是跟capi使用",
            description = "响应结果",
            parameters = {
                    @ParamDoc(
                            name = "request",
                            description = "获取推荐地址参数"
                    )},
            returnValueDescription = "返回结果",
            exceptions = {
                    @ExceptionDoc(type = TException.class, description = "Thrift异常")}
    )
    @ThriftMethod
    BaseResponse<GetRecommendAddressResponse>  getRecommendAddress(GetRecommendAddressRequest request) throws TException;

    @MethodDoc(
            displayName = "地址编辑页，气泡层，最近三个地址的用户名、手机号、区号",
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
    BaseResponse<List<NamePhoneItem>>  getNamePhoneList(GetNamePhoneRequest request) throws TException;

    @MethodDoc(
            displayName = "根据经纬度重新定位地址数据: businessCode=1 && ab=2 && 用户当前地址与选点地址不匹配, 则反回用户1km内的最优地址; businessCode=2, 返回用户当前300m内的最近地址",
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
    BaseResponse<RelocationAddressResponse>  relocateAddress(RelocationAddressRequest request) throws TException;
}
