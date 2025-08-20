package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import lombok.Data;

@Data
@ThriftStruct
public class SnapshotDiffRequest {

    @ThriftField(1)
    @FieldDoc(
            description = "地址id",
            example = {}
    )
    private long addressId;
}
