package com.sankuai.sailortrade.address.server.bcp.thrift;

import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftServerPublisher;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.server.bcp.client.ShopAddressBcpService;
import com.sankuai.sailortrade.address.server.bcp.service.ShopAddressBcpOperateService;
import com.sankuai.sailortrade.address.server.filter.ProviderFilter;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * @author ZhengXu
 * @date 2023/10/13 12:59 下午
 */
@Slf4j
@ThriftServerPublisher(port = 8413, enableExtendProperty = true, filters = {ProviderFilter.class})
public class ShopAddressBcpServiceImpl implements ShopAddressBcpService {

    @Resource
    private ShopAddressBcpOperateService shopAddressBcpOperateService;

    @Override
    public BaseResponse<Boolean> cacheCheckAndRefresh(Long shopId) {
        BaseResponse<Boolean> response = new BaseResponse<>();
        Boolean result = shopAddressBcpOperateService.cacheCheckAndRefresh(shopId);
        response.success(result);
        return response;
    }

}
