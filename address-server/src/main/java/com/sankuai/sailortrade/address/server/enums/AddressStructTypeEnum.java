package com.sankuai.sailortrade.address.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AddressStructTypeEnum {
    STRUCT_TYPE((byte) 0, "结构化地址类型"),
    NOT_STRUCT_TYPE((byte) 1, "非结构化地址类型"),
    ;

    private byte code;

    private String desc;


}
