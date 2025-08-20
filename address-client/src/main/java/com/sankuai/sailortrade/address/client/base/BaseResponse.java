package com.sankuai.sailortrade.address.client.base;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * @author : panzm
 * Created on 2022/12/30
 */
@Data
@ThriftStruct
public class BaseResponse<T> {
    @ThriftField(1)
    private Integer code;
    @ThriftField(2)
    private String message;
    @ThriftField(3)
    private T data;


    public BaseResponse() {

    }

    public BaseResponse(T data) {
        this("", data);
    }

    public BaseResponse(String message, T data) {
        this(TRespCodeEnum.SUCCESS, message, data);
    }

    public BaseResponse(TRespCodeEnum code, String message, T data) {
        this.code = code.getCode();
        this.message = message;
        this.data = data;
    }

    public static <T> BaseResponse<T> newWithData(T data) {
        BaseResponse<T> result = new BaseResponse<>();
        result.setCode(TRespCodeEnum.SUCCESS.getCode());
        result.setMessage("");
        result.setData(data);
        return result;
    }

    public static <T> BaseResponse<T> fromRespCode(TRespCodeEnum respCodeEnum, String message) {
        BaseResponse<T> result = new BaseResponse<>();
        result.setCode(respCodeEnum.getCode());
        result.setMessage(message);
        return result;
    }

    public static <T> BaseResponse<T> fromRespCodeAndData(TRespCodeEnum respCodeEnum, String message,T data) {
        BaseResponse<T> result = new BaseResponse<>();
        result.setCode(respCodeEnum.getCode());
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    public static <T> BaseResponse<T> fromException(Exception e) {
        BaseResponse<T> result = new BaseResponse<>();
        result.setCode(TRespCodeEnum.SYS_EXCEPTION.getCode());
        result.setMessage(e.getMessage());
        return result;
    }

    @SuppressWarnings("unchecked")
    public <E extends BaseResponse<T>> E success() {
        return success(null);
    }
    @SuppressWarnings("unchecked")
    public <E extends BaseResponse<T>> E success(T data) {
        this.code = TRespCodeEnum.SUCCESS.getCode();
        this.message = "";
        this.data = data;
        return (E) this;
    }


    public <E extends BaseResponse<T>> E fail(TRespCodeEnum tRespCodeEnum, String message) {
        return fail(tRespCodeEnum, message, null);
    }

    public <E extends BaseResponse<T>> E  fail(TRespCodeEnum tRespCodeEnum, String message, T data) {
        this.setCode(tRespCodeEnum.getCode());
        this.setMessage(message);
        this.setData(data);
        return (E) this;
    }


    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.SHORT_PREFIX_STYLE);
    }
}