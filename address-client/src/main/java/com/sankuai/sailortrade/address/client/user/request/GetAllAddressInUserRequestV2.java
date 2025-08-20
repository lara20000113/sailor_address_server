package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

@TypeDoc(
        description = "获得用户收货地址"
)
@Data
@ThriftStruct
public class GetAllAddressInUserRequestV2 {
    @ThriftField(1)
    @FieldDoc(
            description = "[必填] 请求的场景: 1.我的; 2. 提单页; 3. 首页",
            example = {}
    )
    private Integer scene;

    @FieldDoc(
            description = "订单页keeta店铺id。",
            example = {}
    )
    @ThriftField(2)
    private Long shopId;

    @FieldDoc(
            description = "用户当前纬度",
            example = {}
    )
    @ThriftField(3)
    private String userLatitude;

    @FieldDoc(
            description = "用户当前经度",
            example = {}
    )
    @ThriftField(4)
    private String userLongitude;

    @FieldDoc(
            description = "[非必填] 订单来源  不传或传0->主站；1->一口价专区",
            example = {}
    )
    @ThriftField(5)
    private Integer orderSource;

    @FieldDoc(
            description = "[必填] 小象 / keeta 业务线",
            example = {}
    )
    @ThriftField(6)
    private String bizLine;

    @FieldDoc(
            description = "订单页小象前置仓id",
            example = {}
    )
    @ThriftField(7)
    private Long poiId;


    @FieldDoc(
            description = "前端ab:  1:A类, 2: B类 逻辑",
            example = {}
    )
    @ThriftField(8)
    private Integer ab;

    @FieldDoc(
            description = "[非必填] 前端页面版本, 用来区分新老业务页面兼容情况",
            example = {}
    )
    @ThriftField(9)
    private String bundleVersion;

    @FieldDoc(
            description = "是否使用新icon，keeta3.0 1使用 0不使用",
            example = {}
    )
    @ThriftField(10)
    private Integer labelIconVersion;
}
