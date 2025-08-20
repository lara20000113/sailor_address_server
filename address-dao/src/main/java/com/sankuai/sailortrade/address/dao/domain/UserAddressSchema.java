package com.sankuai.sailortrade.address.dao.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddressSchema {
    /**
     * 列名称：id
     * 列说明：ID
     */
    private Long id;
    /**
     * 列名称：region
     * 列说明：地址region
     */
    private String region;
    /**
     * 列名称：schema
     * 列说明：结构化地址schema
     */
    private String schemaJson;
    /**
     * 列名称：valid
     * 列说明：有效性: 0: 无效,1: 有效
     */
    private Boolean valid;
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
