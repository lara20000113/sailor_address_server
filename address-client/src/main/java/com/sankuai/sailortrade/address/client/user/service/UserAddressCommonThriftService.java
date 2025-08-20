package com.sankuai.sailortrade.address.client.user.service;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.meituan.servicecatalog.api.annotations.MethodDoc;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.user.request.SnapshotDiffRequest;
import org.apache.thrift.TException;

@ThriftService
public interface UserAddressCommonThriftService {

    @MethodDoc(
            displayName = "bcp比对",
            description = "响应结果"
    )
    @ThriftMethod
    BaseResponse<Boolean> snapshotBcpDiff(SnapshotDiffRequest request) throws TException;
}
