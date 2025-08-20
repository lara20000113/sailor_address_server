package com.sankuai.sailortrade.address.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : panzm
 * Created on 2023/3/20
 */
@Getter
@AllArgsConstructor
public enum AddressOperateType {

    SAVE(1), // 这里应该命名为INSERT, 因为SAVE=INSERT + UPDATE. 后面尽量避免这种奇异性命名.
    UPDATE(2),
    ;
    private final Integer operateType;
}
