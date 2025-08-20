package com.sankuai.sailortrade.address.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 地址反查校验类型
 * @author: liuxu39
 * @date: 2023/9/5 19:28
 * Copyright (C) 2023 MTDP
 * All rights reserved
 */
@Getter
@AllArgsConstructor
public enum CheckAddressType {
    CHECK_MANSION_TYPE(1, "校验大厦"),
    CHECK_STREET_TYPE(2, "校验街道"),
    ;

    private Integer code;

    private String desc;


}
