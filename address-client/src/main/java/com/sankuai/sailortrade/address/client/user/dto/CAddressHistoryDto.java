package com.sankuai.sailortrade.address.client.user.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import lombok.Data;

import java.awt.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CAddressHistoryDto {
    private Long orderId;

    private Long userId;

    private String phonePlainText; //明文

    private String unitNumberPlainText;//明文

    private String buildingNumberPlainText;//明文

    private String addressDetailPlainText;//明文

    private String addressLocationPlainText;//明文

    // 从C订单OrderRecipientInfoExt结构体copy过来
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
    private String addressLocation; // 目前是明文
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
}
