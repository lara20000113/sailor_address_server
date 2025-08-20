package com.sankuai.sailortrade.address.client.shop.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.shop.dto.ShopAddressDto;
import lombok.Data;

/**
 * @author : zzd
 * Created on 2023/10.23
 */
@TypeDoc(
        description = "获取管控区域门店"
)
@Data
@ThriftStruct
public class GetShopIdListByPointRequest {
    @ThriftField(1)
    private String polygon;

    @ThriftField(2)
    private Integer cityId;
}
