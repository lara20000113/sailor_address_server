package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

@TypeDoc(
        description = "重新定位用户的收货地址请求, 来源于https://km.sankuai.com/collabpage/2595535410"
)
@Data
@ThriftStruct
public class RelocationAddressRequest {
    @ThriftField(1)
    @FieldDoc(
            description = "1: 定位扩展能力, 判断 用户地址pk临时地址/收货地址 是否为300米内的距离的最近地址. 2:执行addressInDistance的逻辑, 为了合并通过经纬度找地址的逻辑.",
            example = {}
    )
    private Integer businessCode;

    @FieldDoc(
            description = "用户首页定位中的纬度。值为：实际值*1E6（10的6次方）。火星坐标系",
            example = {}
    )
    @ThriftField(2)
    private String userLatitude;

    @FieldDoc(
            description = "用户首页定位中的经度。值为：实际值*1E6（10的6次方）。火星坐标系。",
            example = {}
    )
    @ThriftField(3)
    private String userLongitude;

    @FieldDoc(
            description = "收货地址中的纬度。值为：实际值*1E6（10的6次方）。火星坐标系",
            example = {}
    )
    @ThriftField(4)
    private String addressLatitude;

    @FieldDoc(
            description = "收货地址中的经度。值为：实际值*1E6（10的6次方）。火星坐标系。",
            example = {}
    )
    @ThriftField(5)
    private String addressLongitude;

    @FieldDoc(
            description = "收货地址id",
            example = {}
    )
    @ThriftField(6)
    private Long addressId;

    @FieldDoc(
            description = "页面的版本号",
            example = {}
    )
    @ThriftField(7)
    private String bundleVersion;

    @FieldDoc(
            description = "前端ab:  1:A类 逻辑, 2: B类 逻辑.  理论上不应该有C/D的逻辑, 详见PRD第四章首页功能2: https://km.sankuai.com/collabpage/2505299063",
            example = {}
    )
    @ThriftField(8)
    private Integer ab;
}
