package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/3
 */
@TypeDoc(
        description = "提单时的推荐地址"
)
@Data
@ThriftStruct
public class GetRecommendAddressRequest {
    @FieldDoc(
            description = "用户id",
            example = {}
    )
    @ThriftField(1)
    private Long userId;

    @FieldDoc(
            description = "门店id，推荐地址需在门店配送范围内",
            example = {}
    )
    @ThriftField(2)
    private Long shopId;

    @FieldDoc(
            description = "用户首页定位中的纬度。double值",
            example = {}
    )
    @ThriftField(3)
    private String latitude;

    @FieldDoc(
            description = "用户首页定位中的经度。double值",
            example = {}
    )
    @ThriftField(4)
    private String longitude;

    @FieldDoc(
            description = "订单来源 不传或传0->主站；1->一口价专区 ",
            example = {}
    )
    @ThriftField(5)
    private Integer orderSource;

    @FieldDoc(
            description = "用户首页定位中的cityId",
            example = {}
    )
    @ThriftField(6)
    private Integer cityId;

    @FieldDoc(
            description = "用户首页定位中的region",
            example = {}
    )
    @ThriftField(7)
    private String region;
}
