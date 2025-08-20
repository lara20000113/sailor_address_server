package com.sankuai.sailortrade.address.server.task.once.param;

import lombok.Data;

import java.util.List;

@Data
public class SnapshotSync2TokenServiceParam {
    private Boolean byTimeRange = Boolean.FALSE;
    private String startTime;
    private String endTime;
    private List<String> snapshotCodes;
}
