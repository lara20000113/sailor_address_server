package com.sankuai.sailortrade.address.server.enums;

import java.util.Arrays;

public enum RelocateLogicType {
    DEFAULT(0, "默认"),
    CompareLbs(1, "对比两个经纬度,判断是否一致. 如果不一致, 则返回用户地址中1km内最近的那个"),
    GetNearestAddressByLbs(2, "通过当前用户经纬度获取300m内最近的用户地址");

    private Integer code;
    private String desc;
    RelocateLogicType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static RelocateLogicType getEnumByCode(int code) {
        return Arrays.stream(RelocateLogicType.values()).filter(e -> e.code == code).findFirst().orElse(null);
    }
}
