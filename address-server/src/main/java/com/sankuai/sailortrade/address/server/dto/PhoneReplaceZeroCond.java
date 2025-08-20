package com.sankuai.sailortrade.address.server.dto;

import lombok.Data;

@Data
public class PhoneReplaceZeroCond {
    // 手机号位数
    private int len;
    // true时，忽略长度
    private boolean ignoreLen;
}
