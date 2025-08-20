package com.sankuai.sailortrade.address.client.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ImgStatusEnum {

    WAITING_AUDIT(0, "待审核"),
    AUDIT_PASS(1, "审核通过"),
    AUDIT_REJECT(2, "审核驳回")
    ;

    private Integer code;
    private String desc;
}
