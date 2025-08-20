package com.sankuai.sailortrade.address.client.user.service;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.meituan.servicecatalog.api.annotations.ExceptionDoc;
import com.meituan.servicecatalog.api.annotations.InterfaceDoc;
import com.meituan.servicecatalog.api.annotations.MethodDoc;
import com.meituan.servicecatalog.api.annotations.ParamDoc;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.user.dto.NamePhoneItem;
import com.sankuai.sailortrade.address.client.user.request.DeleteUserAddressRequest;
import com.sankuai.sailortrade.address.client.user.request.GetAddressPopUpDataRequest;
import com.sankuai.sailortrade.address.client.user.request.GetAllAddressInUserRequest;
import com.sankuai.sailortrade.address.client.user.request.GetNamePhoneRequest;
import com.sankuai.sailortrade.address.client.user.request.GetNearbyShopRequest;
import com.sankuai.sailortrade.address.client.user.request.GetRecommendAddressRequest;
import com.sankuai.sailortrade.address.client.user.request.GetUserAddressInDistanceRequest;
import com.sankuai.sailortrade.address.client.user.request.GetUserAddressRequest;
import com.sankuai.sailortrade.address.client.user.request.JudgeServiceAreaRequest;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.client.user.request.snapshot.BatchQuerySnapshotRequest;
import com.sankuai.sailortrade.address.client.user.request.snapshot.QuerySnapshotRequest;
import com.sankuai.sailortrade.address.client.user.response.GetAddressPopUpDataResponse;
import com.sankuai.sailortrade.address.client.user.response.GetAllAddressInUserResponse;
import com.sankuai.sailortrade.address.client.user.response.GetNearbyShopResponse;
import com.sankuai.sailortrade.address.client.user.response.GetRecommendAddressResponse;
import com.sankuai.sailortrade.address.client.user.response.GetUserAddressInDistanceResponse;
import com.sankuai.sailortrade.address.client.user.response.GetUserAddressResponse;
import com.sankuai.sailortrade.address.client.user.response.JudgeServiceAreaResponse;
import com.sankuai.sailortrade.address.client.user.response.SaveOrUpdateUserAddressResponse;
import com.sankuai.sailortrade.address.client.user.response.snapshot.UserAddressSnapshotDto;
import org.apache.thrift.TException;

import java.util.List;

@InterfaceDoc(
        displayName = "用户收获地址快照信息相关接口",
        type = "octo.thrift.annotation",
        description = "用户收获地址快照信息相关接口",
        scenarios = "C端用户地址快照信息"
)
@ThriftService
public interface UserAddressSnapshotThriftService {
    @MethodDoc(
            displayName = "获取用户地址快照信息-查明文",
            description = "响应结果"
    )
    @ThriftMethod
    BaseResponse<UserAddressSnapshotDto> getUserAddressSnapshot(QuerySnapshotRequest request) throws TException;

    @MethodDoc(
            displayName = "获取用户地址快照信息-查明文-从token服务获取",
            description = "响应结果"
    )
    @ThriftMethod
    BaseResponse<UserAddressSnapshotDto> getUserAddressSnapshotFromTokenService(QuerySnapshotRequest request) throws TException;


    @MethodDoc(
            displayName = "获取用户地址快照信息-批量查明文",
            description = "响应结果"
    )
    @ThriftMethod
    BaseResponse<List<UserAddressSnapshotDto>> batchGetUserAddressSnapshot(BatchQuerySnapshotRequest request) throws TException;

    @MethodDoc(
            displayName = "获取用户地址快照信息-批量查明文-从token服务获取",
            description = "响应结果"
    )
    @ThriftMethod
    BaseResponse<List<UserAddressSnapshotDto>> batchGetUserAddressSnapshotFromTokenService(BatchQuerySnapshotRequest request) throws TException;
}
