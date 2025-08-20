package com.sankuai.sailortrade.address.client.user.dto;

import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@TypeDoc(
        description = "用户名、手机号"
)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ThriftStruct
public class NamePhoneItem {
    private String name;
    private String phone;
    private String interCode;
}
