package com.sankuai.sailortrade.address.dao.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddressSnapshot {

    private Long id;

    private String addressSnapshotCode;

    private Long addressId;

    private Long userId;

    private String name;

    private Byte genderId;

    private String interCode;

    private String addressName;

    private String houseNumber;

    private String latitude;

    private String longitude;

    private Integer addressSource;

    private String adminList;

    private String international;

    private String extra;

    private Byte structType;

    private String addressLocationEncrypt;

    private String buildingNumberEncrypt;

    private String unitNumberEncrypt;

    private String phoneEncrypt;

    private String addressDetail;

    private Boolean valid;

    private Long ctime;

    private Long utime;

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
