package com.sankuai.sailortrade.address.client.shop.request;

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
        description = "获取门店地址"
)
@Data
@ThriftStruct
public class GetShopAddressFromMasterRequest {
    @ThriftField(1)
    @FieldDoc(
            description = "门店id",
            example = {}
    )
    private Long shopId;

    @ThriftField(2)
    @FieldDoc(
            description = "查主库场景",
            example = {}
    )
    private Integer masterScene;

    @ThriftField(3)
    @FieldDoc(
            description = "语言",
            example = {}
    )
    private String locale;
}
