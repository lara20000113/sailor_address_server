package com.sankuai.sailortrade.address.client.shop.dto;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author : panzm
 * Created on 2023/1/3
 */
@TypeDoc(
        description = "新增用户地址请求"
)
@Data
@ThriftStruct
public class ShopAddressDto {
    @ThriftField(1)
    @FieldDoc(
            description = "门店Id",
            example = {}
    )
    private Long shopId;

    @ThriftField(2)
    @FieldDoc(
            description = "门店地址",
            example = {}
    )
    private String addressName;

    @ThriftField(3)
    @FieldDoc(
            description = "纬度。内容为double",
            example = {}
    )
    private String latitude;

    @ThriftField(4)
    @FieldDoc(
            description = "经度。内容为double",
            example = {}
    )
    private String longitude;

    @ThriftField(5)
    @FieldDoc(
            description = "二级城市id",
            example = {}
    )
    private Integer secondCityId;

    @ThriftField(6)
    @FieldDoc(
            description = "三级城市id",
            example = {}
    )
    private Integer thirdCityId;

    @ThriftField(7)
    @FieldDoc(
            description = "门店地址多语言",
            example = {}
    )
    private Map<String, String> addressNameI18n;

    @ThriftField(8)
    @FieldDoc(
            description = "一级城市id",
            example = {}
    )
    private Integer firstCityId;

    @ThriftField(9)
    @FieldDoc(
            description = "地址来源",
            example = {}
    )
    private Integer source;

    @ThriftField(10)
    @FieldDoc(
            description = "地址region",
            example = {}
    )
    private String region;

    @ThriftField(11)
    @FieldDoc(
            description = "地址 postCode",
            example = {}
    )
    private String postCode;
}
