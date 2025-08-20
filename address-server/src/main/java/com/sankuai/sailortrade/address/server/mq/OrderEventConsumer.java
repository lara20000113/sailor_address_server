package com.sankuai.sailortrade.address.server.mq;

import com.fasterxml.jackson.databind.JsonNode;
import com.meituan.mafka.client.consumer.ConsumeStatus;
import com.meituan.mafka.client.consumer.IMessageListener;
import com.meituan.mafka.client.message.MafkaMessage;
import com.meituan.mafka.client.message.MessagetContext;
import com.sankuai.sailor.trade.order.client.dto.message.OrderStatusMessageDTO;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Instant;

/**
 * mafka消费者 说明文档 <link>https://km.sankuai.com/custom/onecloud/page/686788799</link>
 */
@Slf4j
@Component
public class OrderEventConsumer implements IMessageListener {

    // 订单状态枚举：10：已提单，20：已支付，30：已确认，40：已完成，50:已取消
    private static final Integer HAD_DONE = 40;

    @Resource
    private UserAddressDao userAddressDao;

    @Override
    public ConsumeStatus recvMessage(MafkaMessage mafkaMessage, MessagetContext messagetContext) {
        log.info("receive msg:{} messagetContext:{}", mafkaMessage, messagetContext);
        try {
            JsonNode bodyJsonNode = Jsons.parseJsonNode((String) mafkaMessage.getBody());
            JsonNode payload = bodyJsonNode.get("payload");
            OrderStatusMessageDTO event = Jsons.treeToValue(payload, OrderStatusMessageDTO.class);
            //进入 已完成 就认为不是新用户了，如果订单取消或者退款通过，还是新用户
            if (shouldProcess(event)) {
                processEvent(event);
            }
            log.info("processed msg:{} messagetContext:{}", mafkaMessage, messagetContext);
            return ConsumeStatus.CONSUME_SUCCESS;
        } catch (Exception e) {
            log.error("process msg exception  msg:{} messagetContext:{}", mafkaMessage, messagetContext, e);
            return ConsumeStatus.RECONSUME_LATER;
        }
    }

    private boolean shouldProcess(OrderStatusMessageDTO event) {
        if (event == null) {
            return false;
        }
        if (HAD_DONE.equals(event.getStatus())) {
            return true;
        }
        return false;
    }

    private void processEvent(OrderStatusMessageDTO event) {
        UserAddress userAddress = new UserAddress();
        userAddress.setId(event.getAddressId());
        userAddress.setLastUseTime(Instant.now().toEpochMilli());
        userAddressDao.updateById(userAddress);
    }
}