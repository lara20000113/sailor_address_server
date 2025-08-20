package com.sankuai.sailortrade.address.server.task.once.param;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class CAddressHistorySyncParam {
    private Long startId = 0L;  // 同步起始ID

    private Long endId = 0L;    // 同步结束ID

    private Boolean forceUpdate = false;

    private Boolean syncBySpecificId = false;

    private List<Long> orderIdList;
}
