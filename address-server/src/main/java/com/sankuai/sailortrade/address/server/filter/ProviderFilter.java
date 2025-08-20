package com.sankuai.sailortrade.address.server.filter;

import com.meituan.dorado.common.RpcRole;
import com.meituan.dorado.rpc.handler.filter.Filter;
import com.meituan.dorado.rpc.handler.filter.FilterHandler;
import com.meituan.dorado.rpc.meta.RpcInvocation;
import com.meituan.dorado.rpc.meta.RpcResult;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.enums.I18nEnum;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.utils.ExceptionUtil;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.InvocationTargetException;

/**
 * @author : panzm
 * Created on 2023/1/15
 */
@Slf4j
public class ProviderFilter implements Filter {
    @Override
    public int getPriority() {
        return Integer.MIN_VALUE;
    }

    @Override
    public RpcResult filter(RpcInvocation invocation, FilterHandler nextHandler) throws Throwable {
        RpcResult result = null;
        long startMs = System.currentTimeMillis();
        try {
            //入参校验，未通过入参校验，直接返回
            // String errMsg = verifyParam(invocation.getArguments());
            // if (StringUtils.isNotEmpty(errMsg)) {
            //     throw ExceptionFactory.bizException(ResponseEnum.PARAM_ERROR.getCode(), errMsg);
            // }
            //执行目标方法
            result = nextHandler.handle(invocation);
        } catch (InvocationTargetException e) {
            result = new RpcResult(BaseResponse.fromException((Exception) e.getTargetException()));
            log.error("#ProviderFilter.filter#InvocationTargetException:{}", ExceptionUtil.getStackTrace(e));
        } catch (IllegalArgumentException e) {
            String message;
            if (StringUtils.isEmpty(e.getMessage())) {
                message = I18nClientHolder.orderClient.getText(I18nEnum.PARAM_ERROR_COMMON.getKey());
            } else {
                message = e.getMessage();
            }
            result = new RpcResult(BaseResponse.fromRespCode(TRespCodeEnum.PARAM_ERROR, message));
            log.error("#ProviderFilter.filter#IllegalArgumentException:{}", ExceptionUtil.getStackTrace(e));
        } catch (BizException e) {
            if (e.getData() != null) {
                result = new RpcResult(BaseResponse.fromRespCodeAndData(e.getCode(), e.getMessage(), e.getData()));
            } else {
                result = new RpcResult(BaseResponse.fromRespCode(e.getCode(), e.getMessage()));
            }
            log.info("#ProviderFilter.filter#BizException:{}", ExceptionUtil.getStackTrace(e));
        } catch (Exception e) {
            result = new RpcResult(BaseResponse.fromException(e));
            log.error("#ProviderFilter.filter#Exception:{}", ExceptionUtil.getStackTrace(e));
        } finally {
            String interfaceName = invocation.getServiceInterface().getName();
            String methodName = invocation.getMethod().getName();
            log.info("interface: {}, method: {}, startTime:{}, cost: {}, param: {}, result: {}",
                    interfaceName,
                    methodName,
                    startMs,
                    System.currentTimeMillis() - startMs,
                    Jsons.writeToString(invocation.getArguments()),
                    StringUtils.abbreviate(Jsons.writeToString(result), 8192)
            );
        }
        return result;
    }

    @Override
    public RpcRole getRole() {
        return RpcRole.PROVIDER;
    }
}
