package com.sankuai.sailortrade.address.client.shop.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.shop.dto.ShopAddressDto;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@TypeDoc(
        description = "门店地址有变化"
)
@Data
@ThriftStruct
public class SaveOrUpdateShopAddressRequest {
    @FieldDoc(
            description = "门店地址",
            example = {}
    )
    @ThriftField(1)
    private ShopAddressDto shopAddress;
}
