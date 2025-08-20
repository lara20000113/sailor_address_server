package com.sankuai.sailortrade.address.server.exception;

import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@Data
@AllArgsConstructor
public class BizException extends RuntimeException {
    private TRespCodeEnum code;
    private Object data;

    public BizException(String message) {
        super(message);
        this.code = TRespCodeEnum.PROCESS_FAIL;
    }

    public BizException(TRespCodeEnum code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(TRespCodeEnum code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public BizException(TRespCodeEnum code, String message,Object data) {
        super(message);
        this.code = code;
        this.data = data;
    }


    public static BizException of(String message) {
        return new BizException(TRespCodeEnum.PROCESS_FAIL, message);
    }

    public static BizException of(TRespCodeEnum code, String message) {
        return new BizException(code, message);
    }

    public static BizException of(TRespCodeEnum code, String message,Object data) {
        return new BizException(code, message,data);
    }

    // public static BizException of(TRespCodeEnum tRespCodeEnum) {
    //     return new BizException(tRespCodeEnum,
    //             StringUtils.isEmpty(tRespCodeEnum.getMsgI18nKey()) ?
    //                     I18nClientHolder.basicClient.getText(tRespCodeEnum.getMsgI18nKey()) : tRespCodeEnum.getMsgI18nKey());
    // }

}
