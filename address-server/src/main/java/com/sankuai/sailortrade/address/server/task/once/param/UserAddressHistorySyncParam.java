package com.sankuai.sailortrade.address.server.task.once.param;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
public class UserAddressHistorySyncParam implements Serializable {
    private static final long serialVersionUID = 154688241843570556L;

    /*
    同步[startId, endId)范围内的用户地址历史记录
     */

    @NonNull
    private Long startId = 0L;  // 同步起始ID

    @NonNull
    private Long endId = 0L;    // 同步结束ID

    @NonNull
    private Integer step = 0;  // 同步步长

    private Boolean syncBySpecificId = false;

    private List<Long> idList;
}
