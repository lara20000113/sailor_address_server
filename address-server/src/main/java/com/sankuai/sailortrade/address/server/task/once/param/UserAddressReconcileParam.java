package com.sankuai.sailortrade.address.server.task.once.param;

import lombok.Data;
import lombok.NonNull;

import java.io.Serializable;

@Data
public class UserAddressReconcileParam implements Serializable {
    private static final long serialVersionUID = -976010948069265168L;

    @NonNull
    private Long startId = 0L;  // 同步起始ID

    @NonNull
    private Long endId = 0L;    // 同步结束ID

    @NonNull
    private Integer step = 1000;  // 同步步长

    @NonNull
    private Integer sleepTimeSecond = 100;

    private Long readQps = 1000L;
}
