package com.sankuai.sailortrade.address.dao.domain;

import lombok.*;

/**
 * 表名称：history_order_address_mapping
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoryOrderAddressMapping {
    /**
     * 列名称：id
     * 列说明：ID
     */
    private Long id;

    /**
     * 列名称：address_snapshot_code
     * 列说明：地址快照表code
     */
    private String addressSnapshotCode;

    /**
     * 列名称：order_id
     * 列说明：关联订单id
     */
    private Long orderId;

    /**
     * 列名称：waybill_id
     * 列说明：关联运单id
     */
    private Long waybillId;

    /**
     * 列名称：ctime
     * 列说明：创建时间
     */
    private Long ctime;

    /**
     * 列名称：utime
     * 列说明：更新时间
     */
    private Long utime;
}