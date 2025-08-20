package com.sankuai.sailortrade.address.client.shop.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

import java.util.List;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@TypeDoc(
        description = "获取门店地址"
)
@Data
@ThriftStruct
public class BatchGetShopAddressRequest {
    @ThriftField(1)
    @FieldDoc(
            description = "门店id列表",
            example = {}
    )
    private List<Long> shopIds;

    @ThriftField(2)
    @FieldDoc(
            description = "语言",
            example = {}
    )
    private String locale;
}
