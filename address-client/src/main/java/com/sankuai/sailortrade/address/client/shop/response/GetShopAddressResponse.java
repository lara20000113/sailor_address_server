package com.sankuai.sailortrade.address.client.shop.response;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.shop.dto.ShopAddressDto;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/3
 */

@TypeDoc(
        description = "获取门店地址"
)
@Data
@ThriftStruct
public class GetShopAddressResponse {

    @ThriftField(1)
    private ShopAddressDto shopAddress;
}
