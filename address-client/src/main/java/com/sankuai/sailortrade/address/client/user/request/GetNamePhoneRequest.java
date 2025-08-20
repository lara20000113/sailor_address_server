package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

@TypeDoc(
        description = "获取用户姓名和手机号气泡入参"
)
@Data
@ThriftStruct
public class GetNamePhoneRequest {
    @ThriftField(1)
    @FieldDoc(
            description = "userId",
            example = {}
    )
    private long userId;
}
