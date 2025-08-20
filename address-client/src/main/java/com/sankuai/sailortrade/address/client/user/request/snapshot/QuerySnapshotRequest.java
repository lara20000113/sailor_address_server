package com.sankuai.sailortrade.address.client.user.request.snapshot;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import lombok.Data;

@Data
@ThriftStruct
public class QuerySnapshotRequest {

    @ThriftField(1)
    @FieldDoc(
            description = "快照地址code",
            example = {}
    )
    private String addressSnapshotCode;

    @ThriftField(2)
    @FieldDoc(
            description = "使用场景",
            example = {}
    )
    private String scene;
}
