package com.sankuai.sailortrade.address.client.user.dto;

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
        description = "地址行政区划信息"
)
@Data
@ThriftStruct
public class AddressAdmin {

    @FieldDoc(
            description = "行政区名",
            example = {}
    )
    @ThriftField(1)
    private String name;

    @FieldDoc(
            description = "行政区级别",
            example = {}
    )
    @ThriftField(2)
    private int level;

    @FieldDoc(
            description = "行政区级别描述",
            example = {}
    )
    @ThriftField(3)
    private String desc;
}
