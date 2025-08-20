package com.sankuai.sailortrade.address.client.base;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
public enum TRespCodeEnum {
    // 错误码规范：https://km.sankuai.com/collabpage/1547815633

    SUCCESS(0, "成功", ""),
    // 客户端错误码枚举
    /**
     * 总的参数错误
     * 这里有些特殊：通用的错误文案在order里
     */
    PARAM_ERROR(101002000, "请求参数错误", ""),
    /**
     * 各个细粒度的参数错误
     */
    // LACK_PARAM(101002100, "缺少请求参数", ""),
    // FORMAT_ERROR(101002200, "参数格式错误", ""),
    // RANGE_ERROR(101002300, "参数范围错误", ""),
    // NOT_PERMISSION(101002500, "没有请求权限", ""),

    // 业务逻辑错误码枚举
    /**
     * 总的业务处理失败
     */
    PROCESS_FAIL(201002100, "操作失败", ""),
    /**
     * 各个细粒度的业务处理失败
     */
    OUT_OF_DELIVERY_AREA(201002200, "超出商家配送范围", ""),
    OUT_OF_SERVICE_AREA(201002201, "超出服务范围", ""),

    ADDRESS_NOT_SUIT_RECOMMEND(201002202, "虽然有地址，但是都不适合推荐", ""),
    ADDRESS_OUT_COUNT_LIMIT(201002203, "用户地址数量到达上限", "address_limit_upper2"),
    ADDRESS_CHECK_DISTANCE(201002204, "用户地图选点位置与大厦名称对应地点不符，触发推荐更新", ""),
    HAS_BAD_WORDS(201002205, "触发内容风控", ""),

    // 系统异常错误码枚举
    /**
     * 总的系统异常
     */
    SYS_EXCEPTION(301002000, "系统异常", ""),
    /**
     * 各个细粒度的系统异常
     */
    NETWORK_EXCEPTION(301002100, "网络异常", ""),
    REQUEST_TIMEOUT(301002110, "请求超时", ""),
;

    final Integer code;
    final String desc;
    final String msgI18nKey;

    TRespCodeEnum(Integer code, String desc, String msgI18nKey) {
        this.code = code;
        this.desc = desc;
        this.msgI18nKey = msgI18nKey;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsgI18nKey() {
        return msgI18nKey;
    }
}
