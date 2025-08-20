package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@TypeDoc(
        description = "获得用户收货地址"
)
@Data
@ThriftStruct
public class GetAllAddressInUserRequest {
    @ThriftField(1)
    @FieldDoc(
            description = "什么场景下获取用户的所有地址 1.我的 2.提单页",
            example = {}
    )
    private Integer scene;

    @ThriftField(2)
    private Long shopId;

    @FieldDoc(
            description = "用户定位中的纬度。",
            example = {}
    )
    @ThriftField(3)
    private String userLatitude;

    @FieldDoc(
            description = "用户定位中的经度。",
            example = {}
    )
    @ThriftField(4)
    private String userLongitude;

    @FieldDoc(
            description = "订单来源 不传或传0->主站；1->一口价专区 ",
            example = {}
    )
    @ThriftField(5)
    private Integer orderSource;
}
