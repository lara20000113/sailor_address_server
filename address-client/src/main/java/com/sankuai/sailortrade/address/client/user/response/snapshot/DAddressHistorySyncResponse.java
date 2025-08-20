package com.sankuai.sailortrade.address.client.user.response.snapshot;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import lombok.Data;

@Data
@ThriftStruct
public class DAddressHistorySyncResponse {
    @ThriftField(1)
    @FieldDoc(
            description = "运单id",
            example = {}
    )
    private Long waybillId;

    @ThriftField(2)
    @FieldDoc(
            description = "代码生成的快照表唯一id",
            example = {}
    )
    private String addressSnapshotCode;

    @ThriftField(3)
    @FieldDoc(
            description = "ctime",
            example = {}
    )
    private Long ctime;

    @ThriftField(4)
    @FieldDoc(
            description = "更新时间",
            example = {}
    )
    private Long utime;
}
