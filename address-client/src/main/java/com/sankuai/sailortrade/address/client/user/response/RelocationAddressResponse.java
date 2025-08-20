package com.sankuai.sailortrade.address.client.user.response;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import lombok.Data;

@TypeDoc(
        description = "重新定位用户的收货地址返回值, 来源于https://km.sankuai.com/collabpage/2595535410"
)
@Data
@ThriftStruct
public class RelocationAddressResponse {
    @FieldDoc(
            description = "1: 定位扩展能力, 判断 用户地址pk临时地址/收货地址 是否为300米内的距离, 如果不是则返回1km内的一个最好的地址. 2:执行addressInDistance的逻辑, 返回用户经纬度300m内最近的地址.",
            example = {}
    )
    @ThriftField(1)
    private Integer businessCode;

    @FieldDoc(
            description = "针对businessCode=2, 返回是否为同一个地址",
            example = {}
    )
    @ThriftField(2)
    private Boolean isSameAddress;

    @FieldDoc(
            description = "针对businessCode=2, 返回不是同一个地址情况下的提示文案",
            example = {}
    )
    @ThriftField(3)
    private String relocationText;

    @FieldDoc(
            description = "区域",
            example = {}
    )
    @ThriftField(4)
    private String region;

    @FieldDoc(
            description = "前端ab:  1:A类 逻辑, 2: B类 逻辑.  理论上不应该有C/D的逻辑, 详见PRD第四章首页功能2: https://km.sankuai.com/collabpage/2505299063",
            example = {}
    )
    @ThriftField(5)
    private Integer ab;

    @FieldDoc(
            description = "businessCode=1  && ab=2, 返回当前用户经纬度1km内的最近地址; businessCode=2, 返回当前用户经纬度内最近的地址",
            example = {}
    )
    @ThriftField(6)
    private UserAddressDto userAddressDto;

    @FieldDoc(
            description = "extMsg",
            example = {}
    )
    @ThriftField(7)
    private String extMsg;
}
