package com.sankuai.sailortrade.address.server.task.once.param;

import lombok.Data;

import java.util.List;

@Data
public class UserAddressRegionParam {
    private List<Long> ids;
    private String international;
}
