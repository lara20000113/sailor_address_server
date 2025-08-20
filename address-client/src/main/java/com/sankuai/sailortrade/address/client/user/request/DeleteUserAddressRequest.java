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
        description = "删除用户收货地址"
)
@Data
@ThriftStruct
public class DeleteUserAddressRequest {

    @ThriftField(1)
    @FieldDoc(
            description = "地址id",
            example = {}
    )
    private String addressId;
}
