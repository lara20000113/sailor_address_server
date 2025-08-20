package com.sankuai.sailortrade.address.server.pojo;

import lombok.Data;

/**
 * @description: 虚拟订单服务
 * @author: zzd
 * @date: 2023/11/20
 */
@Data
public class SensitiveTokenDataFixReq {
    private int retryTime = 0;
    private long addressId;
}
