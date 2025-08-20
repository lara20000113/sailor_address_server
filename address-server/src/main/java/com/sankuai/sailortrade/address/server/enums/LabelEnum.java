package com.sankuai.sailortrade.address.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum LabelEnum {

    HOME(1, "address_label_home", "家"),
    OFFICE(2, "address_label_office", "公司"),
    WORK(3, "address_label_gathering", "聚合"),
    OTHERS(99, "address_label_others", "其他")

    ;

    private Integer code;
    private String i8nKey;
    private String desc;

}
