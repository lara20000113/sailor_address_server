package com.sankuai.sailortrade.address.client.user.response;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/30
 */
@Data
@ThriftStruct
public class GetNearbyShopResponse {

    @ThriftField(1)
    private Boolean hasShop;

    @ThriftField(2)
    private String poiName;

    @ThriftField(3)
    private String address;

    @ThriftField(4)
    @FieldDoc(
            description = "定位点的具体信息，包含了上面的poiName和address",
            example = {}
    )
    private String poiInfo;
}
