package com.sankuai.sailortrade.address.dao.domain;

import lombok.*;

/**
 * 表名称：user_address
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress {
    /**
     * 列名称：id
     * 列说明：ID
     */
    private Long id;

    /**
     * 列名称：user_id
     * 列说明：用户id
     */
    private Long userId;

    /**
     * 列名称：name
     * 列说明：收货人姓名
     */
    private String name;

    /**
     * 列名称：gender_id
     * 列说明：性别：1 先生 2 女士
     */
    private Byte genderId;

    /**
     * 列名称：inter_code
     * 列说明：电话号码国际区号
     */
    private String interCode;

    /**
     * 列名称：phone
     * 列说明：收货人电话
     */
    private String phone;

    /**
     * 列名称：address_name
     * 列说明：POI点的名称
     */
    private String addressName;

    /**
     * 列名称：house_number
     * 列说明：门牌号
     */
    private String houseNumber;

    /**
     * 列名称：unit_number
     * 列说明：单位号码/楼层
     */
    private String unitNumber;

    /**
     * 列名称：building_number
     * 列说明：期数/座数
     */
    private String buildingNumber;

    /**
     * 列名称：address_location
     * 列说明：收货地址位置信息
     */
    private String addressLocation;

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
     * 列名称：address_source
     * 列说明：地址来源
     */
    private Integer addressSource;

    /**
     * 列名称：admin_list
     * 列说明：行政区域和道路信息
     */
    private String adminList;

    /**
     * 列名称：international
     * 列说明：国际化信息：地区、语言、时区
     */
    private String international;

    /**
     * 列名称：extra
     * 列说明：扩展信息,json字串
     */
    private String extra;

    /**
     * 列名称：last_use_time
     * 列说明：收货地址最近使用时间
     */
    private Long lastUseTime;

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
     * 列名称：phone_token
     * 列说明：收货电话token
     */
    private String phoneToken;

    /**
     * 列名称：building_number_encrypt
     * 列说明：楼栋号加密
     */
    private String buildingNumberEncrypt;

    /**
     * 列名称：unit_number_encrypt
     * 列说明：单元号加密
     */
    private String unitNumberEncrypt;

    /**
     * 列名称：phone_encrypt
     * 列说明：电话加密
     */
    private String phoneEncrypt;

    /**
     * 列名称：struct_type
     * 列说明：结构类型 0-结构地址类型 1-沙特非结构地址类型
     */
    private Byte structType;

    /**
     * 列名称：address_detail
     * 列说明：非结构化地址详情（沙特）
     */
    private String addressDetail;

    /**
     * 列名称：address_location_encrypt
     * 列说明：位置信息encrypt
     */
    private String addressLocationEncrypt;

    /**
     * 列名称：address_snapshot_code
     * 列说明：快照表生成的code
     */
    private String addressSnapshotCode;

    /**
     * 列名称：biz_line
     * 列说明：业务线code
     */
    private String bizLine;

    /**
     * 列名称：customer_type
     * 列说明：用户类型 C B D端
     */
    private Byte customerType;

    /**
     * 列名称：details_V2_Encrypt
     * 列说明：gcc+mega 新增结构化地址信息
     */
    private String detailsV2Encrypt;

    /**
     * 列名称：region
     * 列说明：地址所属region
     */
    private String region;
}