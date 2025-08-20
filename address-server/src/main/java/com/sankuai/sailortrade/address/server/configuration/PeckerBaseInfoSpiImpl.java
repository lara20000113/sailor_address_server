package com.sankuai.sailortrade.address.server.configuration;

import com.meituan.dorado.rpc.meta.RpcInvocation;
import com.meituan.mtrace.Tracer;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.tsp.pecker.trace.spi.PeckerTraceThriftBaseInfoSpi;
import com.sankuai.tsp.pecker.trace.vo.BaseInfoExtVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author : panzm
 * Created on 2023/3/21
 */
@Service
public class PeckerBaseInfoSpiImpl implements PeckerTraceThriftBaseInfoSpi {

    @Override
    public String getUuid(RpcInvocation rpcInvocation) {
        return ApiContextHelper.getCommonParam().getUuid();
    }

    @Override
    public String getUserId(RpcInvocation rpcInvocation) {
        long userId = ApiContextHelper.getCommonParam().getUserId();
        return userId <= 0 ? StringUtils.EMPTY : String.valueOf(userId);
    }

    @Override
    public String getPoiId(RpcInvocation rpcInvocation) {
        return null;
    }

    @Override
    public String getCustomInfo(RpcInvocation rpcInvocation) {
        return null;
    }

    @Override
    public boolean isAlphaChannelRequest(RpcInvocation rpcInvocation) {
        //判断是否是内测包 如果是内测包 返回true 链路就会能采集了
        String mpFlag = Tracer.getContext("mpFlag");
        return "23".equals(mpFlag);
    }

    @Override
    public List<BaseInfoExtVO> getExtInfo(RpcInvocation rpcInvocation) {
        return Collections.emptyList();
    }
}
