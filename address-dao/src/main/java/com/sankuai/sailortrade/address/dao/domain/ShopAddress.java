package com.sankuai.sailortrade.address.dao.domain;

import lombok.*;

/**
 * 表名称：shop_address
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShopAddress {
    /**
     * 列名称：id
     * 列说明：ID
     */
    private Long id;

    /**
     * 列名称：shop_id
     * 列说明：商家id
     */
    private Long shopId;

    /**
     * 列名称：address_name
     * 列说明：商家地址
     */
    private String addressName;

    /**
     * 列名称：second_city_id
     * 列说明：二级城市id
     */
    private Integer secondCityId;

    /**
     * 列名称：third_city_id
     * 列说明：三级城市id
     */
    private Integer thirdCityId;

    /**
     * 列名称：latitude
     * 列说明：纬度
     */
    private String latitude;

    /**
     * 列名称：longitude
     * 列说明：经度
     */
    private String longitude;

    /**
     * 列名称：extra
     * 列说明：扩展信息,json串
     */
    private String extra;

    /**
     * 列名称：ctime
     * 列说明：创建时间
     */
    private Long ctime;

    /**
     * 列名称：utime
     * 列说明：更新时间
     */
    private Long utime;

    /**
     * 列名称：valid
     * 列说明：有效性: 0: 无效,1: 有效
     */
    private Boolean valid;

    /**
     * 列名称：first_city_id
     * 列说明：一级城市id
     */
    private Integer firstCityId;

    /**
     * 列名称：source
     * 列说明：地址更新来源, 1-BD, 2-坐标纠错
     */
    private Byte source;

    /**
     * 列名称：region
     * 列说明：地址region
     */
    private String region;

    /**
     * 列名称：postCode
     * 列说明：地址postCode
     */
    private String postCode;

}