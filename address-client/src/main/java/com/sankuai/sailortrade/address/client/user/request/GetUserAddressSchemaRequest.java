package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

@TypeDoc(
        description = "根据region获取结构化地址数据schema"
)
@Data
@ThriftStruct
public class GetUserAddressSchemaRequest {
    @ThriftField(1)
    @FieldDoc(
            description = "region",
            example = {}
    )
    private String region;
}
