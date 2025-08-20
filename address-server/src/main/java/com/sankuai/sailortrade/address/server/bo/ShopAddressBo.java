package com.sankuai.sailortrade.address.server.bo;

import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/13
 */
@Data
public class ShopAddressBo {
    private Long shopId;

    /**
     * 列名称：address_name
     * 列说明：商家地址
     */
    private String addressName;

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
     * 列名称：first_city_id
     * 列说明：一级城市id
     */
    private Integer firstCityId;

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

    private Boolean valid;

    /**
     * 列名称：extra
     * 列说明：扩展信息,json串
     */
    private String extra;
    /**
     * 列名称：source
     * 列说明：地址来源，1-bd 2-坐标纠错
     */
    private Integer source;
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
