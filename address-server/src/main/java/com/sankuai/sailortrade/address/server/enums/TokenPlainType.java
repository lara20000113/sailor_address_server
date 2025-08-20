package com.sankuai.sailortrade.address.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: token明文类型
 * @author: zzd
 * @date: 2023/11/10
 * Copyright (C) 2023 MTDP
 * All rights reserved
 */
//
@Getter
@AllArgsConstructor
public enum TokenPlainType {
    PHONE(1),
    EMAIL(2),
    BANK_CARD(3),
    ID(4),
    OTHER(0),
    ADDRESS(5)
    ;
    private final Integer value;

}
