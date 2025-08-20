package com.sankuai.sailortrade.address.server.utils;

/**
 * @author : panzm
 * Created on 2023/3/18
 */
public class CatConstant {
    //用户有地址 但是没有可推荐的
    public static final String TYPE_ADDRESS_NOT_SUIT_RECOMMEND = "ADDRESS_NOT_SUIT_RECOMMEND";

    //内容审核不通过
    public static final String TYPE_CONTENT_INVALID = "CONTENT_INVALID";

    //用户地址信息超长
    public static final String TYPE_ADDRESS_LOCATION_OUT_LENGTH = "ADDRESS_LOCATION_OUT_LENGTH";

    //用户地址条数超限
    public static final String TYPE_ADDRESS_COUNT_OUT_LIMIT = "ADDRESS_COUNT_OUT_LIMIT";

    /**
     * 服务范围校验结果不一致
     */
    public static final String TYPE_JUDGE_IN_SERVICE_INCONSISTENT = "JUDGE_IN_SERVICE_INCONSISTENT";

    /**
     * 服务范围校验结果
     */
    public static final String TYPE_JUDGE_IN_SERVICE_RESULT = "JUDGE_IN_SERVICE_RESULT";

    /**
     * 门店地址bcp检测
     */
    public static final String SHOP_ADDRESS_CACHE_BCP_CHECK = "SHOP_ADDRESS_CACHE_BCP_CHECK";

    /**
     * 命中反查逻辑距离区间
     */
    public static final String ACCORD_WITH_CHECK_DISTANCE_CHECK = "ACCORD_WITH_CHECK_DISTANCE_CHECK";

    /**
     * 结构化地址类型
     */
    public static final String TYPE_ADDRESS_STRUCT = "TYPE_ADDRESS_STRUCT";

    /**
     * 电子围栏-通常获取cityID
     */
    public static final String TYPE_FENCE_COMMON_PARAM_HAVE_CITY_ID = "TYPE_FENCE_COMMON_PARAM_HAVE_CITY_ID";
}
