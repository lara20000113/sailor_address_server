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
        description = "获取用户一定距离内的地址"
)
@Data
@ThriftStruct
public class GetUserAddressInDistanceRequest {

    @ThriftField(1)
    @FieldDoc(
            description = "纬度。",
            example = {}
    )
    private String userLatitude;

    @ThriftField(2)
    @FieldDoc(
            description = "经度。",
            example = {}
    )
    private String userLongitude;
}
