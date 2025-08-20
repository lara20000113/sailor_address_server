package com.sankuai.sailortrade.address.server.bcp.client;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.meituan.servicecatalog.api.annotations.InterfaceDoc;
import com.meituan.servicecatalog.api.annotations.MethodDoc;
import com.sankuai.sailortrade.address.client.base.BaseResponse;

/**
 * @author ZhengXu
 * @date 2023/10/13 12:55 下午
 */
@ThriftService
@InterfaceDoc(
        type = "octo.thrift.annotation",
        displayName = "门店地址BCP检测接口",
        description = "门店地址BCP检测接口",
        scenarios = "门店地址BCP检测接口"
)
public interface ShopAddressBcpService {

    @MethodDoc(
            displayName = "检查缓存是否一致，不一致的话刷新缓存",
            description = "",
            parameters = {
            },
            returnValueDescription = "执行结果"
    )
    @ThriftMethod
    BaseResponse<Boolean> cacheCheckAndRefresh(Long shopId);

}
