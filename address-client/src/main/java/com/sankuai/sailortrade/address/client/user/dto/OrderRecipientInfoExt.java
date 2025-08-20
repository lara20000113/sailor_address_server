package com.sankuai.sailortrade.address.client.user.dto;

import com.meituan.servicecatalog.api.annotations.FieldDoc;
import lombok.Data;

@Data
public class OrderRecipientInfoExt {

    @FieldDoc(
            description = "收货地址id",
            example = {}
    )
    private Long id;
    @FieldDoc(
            description = "收货地址经度",
            example = {}
    )
    private String latitude;
    @FieldDoc(
            description = "收货地址纬度",
            example = {}
    )
    private String longitude;
    @FieldDoc(
            description = "收货人姓名",
            example = {}
    )
    private String name;
    @FieldDoc(
            description = "性别",
            example = {}
    )
    private String gender;
    @FieldDoc(
            description = "收货手机号token",
            example = {}
    )
    private String phoneToken;
    @FieldDoc(
            description = "收货手机号密文",
            example = {}
    )
    private String phoneEnc;
    @FieldDoc(
            description = "区号",
            example = {}
    )
    private String interCode;
    @FieldDoc(
            description = "门牌号",
            example = {}
    )
    private String houseNumber;
    @FieldDoc(
            description = "街道号",
            example = {}
    )
    private String addressName;
    @FieldDoc(
            description = "行政区",
            example = {}
    )
    private String addressLocation;
    @FieldDoc(
            description = "楼栋单元号密文",
            example = {}
    )
    private String unitNumberEnc;
    @FieldDoc(
            description = "楼栋号密文",
            example = {}
    )
    private String buildingNumberEnc;
    @FieldDoc(
            description = "地址更新时间",
            example = {}
    )
    private Long utime;
    @FieldDoc(
            description = "地址扩展信息",
            example = {}
    )
    private String extra;


    @FieldDoc(
            description = "非结构化地址详情 ，密文",
            example = {}
    )
    private String detailEncrypt;

    @FieldDoc(
            description = "0-结构化地址 1-沙特非结构化地址",
            example = {}
    )
    private Integer structType;

    @FieldDoc(
            description = "地址快照code",
            example = {}
    )
    private String ascode;
}