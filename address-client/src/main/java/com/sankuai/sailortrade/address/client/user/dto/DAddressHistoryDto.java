package com.sankuai.sailortrade.address.client.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class DAddressHistoryDto {
    private String tableName;

    private Long timestamp;

    private SimplifiedWaybill data;

    @Data
    public static class SimplifiedWaybill {
        /**
         * 主键id
         */
        private Long id;

        /**
         * 订单id
         */
        @JsonProperty("platform_order_id")
        private String platformOrderId;

        /**
         * 收件方地址
         */
        @JsonProperty("recipient_address")
        private String recipientAddress;

        /**
         * 收件人地址详情
         */
        @JsonProperty("recipient_address_detail")
        private String recipientAddressDetail;
    }
}
