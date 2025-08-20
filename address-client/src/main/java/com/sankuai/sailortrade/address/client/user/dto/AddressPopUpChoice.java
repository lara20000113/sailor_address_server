package com.sankuai.sailortrade.address.client.user.dto;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : panzm
 * Created on 2023/1/6
 */
@Data
@ThriftStruct
@AllArgsConstructor
@NoArgsConstructor
public class AddressPopUpChoice {
    @ThriftField(1)
    @FieldDoc(
            description = "1. 使用我现时的位置 2.手动输入其他位置",
            example = {}
    )
    private Integer type;
    @ThriftField(2)
    private String desc;
}
