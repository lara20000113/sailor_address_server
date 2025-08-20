package com.sankuai.sailortrade.address.server.enums;

import com.sankuai.sailortrade.address.server.utils.LionUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ZhengXu
 * @date 2023/3/2 3:35 下午
 */
@Getter
@AllArgsConstructor
public enum LionKeyEnum {

    USER_ADDRESS_LOCATION_MAX_LENGTH("user.address.location.max.length", "收货地址位置信息最大长度限制", "200"),

    USER_ADDRESS_COUNT_LIMIT("user.address.count.limit", "用户地址条数上限", "30"),
    USER_ADDRESS_COUNT_LIMIT_SWITCH("user.address.count.limit.switch", "用户地址条数上限开关", "false"),

    ///////////////////////////begin 灰度开关相关/////////////////////////////
    USER_ADDRESS_LBS_CITY_INFO_SWITCH("user.address.lbs.city.info.switch","从LBS侧获取城市信息(用于存入收货地址)", "true"),
    ///////////////////////////end 灰度开关相关/////////////////////////////

    JUDGE_USER_IN_SERVICE_CHANGE_MASTER_SWITCH("judge.user.in.service.change.master.switch", "服务范围校验接口切换总开关", "false"),
    JUDGE_USER_IN_SERVICE_CHANGE_RETURN_SWITCH("judge.user.in.service.change.return.switch", "服务范围校验接口切换返回开关", "false"),
    JUDGE_USER_IN_SERVICE_CHANGE_GRAY_RATIO("judge.user.in.service.change.gray.ratio", "服务范围校验接口切换灰度比例", "0"),

    SHOP_ADDRESS_BILINGUAL_SWITCH("shop.address.bilingual.switch", "门店地址双语开关", "false"),
    USER_ADDRESS_CHECK_DISTANCE_SWITCH("user.address.check.distance.switch","用户选点poi反查地址距离", "true"),
    USER_ADDRESS_CHECK_DISTANCE_MIN_CONFIG("user.address.check.distance.min.config","用户选点poi反查地址距离最小值配置", "150"),
    USER_ADDRESS_CHECK_DISTANCE_MAX_CONFIG("user.address.check.distance.max.config","用户选点poi反查地址距离最大值配置", "1000"),

    SHOP_ADDRESS_CACHE_REFRESH_BY_MASTER_SWITCH("shop.address.cache.refresh.by.master.switch", "门店地址缓存刷新走主库开关", "true"),

    USER_ADDRESS_HOME_PAGE_STRUCT_SWITCH("user.address.home_page_struct.switch","首页地址结构化开关", "true"),

    EXTRA_SECURITY_FIELDS("shop.address.extra.security.fields", "地址extra里的需要过风控的字段", ""),
    SENSITIVE_OUTPUT_PROVIDE_SWITCH("sensitive_output_provide_switch","敏感信息提供明文字段控制","true"),
    SUPPORT_SENSITIVE_TOKEN_FIX("support_sensitive_token_fix","敏感信息token服务异常修复开关","false"),

    USER_ADDRESS_SNAPSHOT_QUERY_FROM_MASTER_SWITCH("user.address.snapshot.query.from.master.switch", "用户地址快照查询走主库开关", "false")
    ;

    private String key;

    private String desc;

    private String defaultValue;

    public Integer getIntegerValue() {
        return LionUtils.getIntegerValue(this.key, this.defaultValue);
    }

    public Boolean getBooleanValue() {
        return LionUtils.getBooleanValue(this.key, this.defaultValue);
    }

}
