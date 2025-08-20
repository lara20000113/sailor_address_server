package com.sankuai.sailortrade.address.server.mafka.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.meituan.mafka.client.consumer.ConsumeStatus;
import com.meituan.mafka.client.consumer.IMessageListener;
import com.meituan.mafka.client.message.MafkaMessage;
import com.meituan.mafka.client.message.MessagetContext;
import com.sankuai.sailor.trade.order.client.dto.message.OrderStatusMessageDTO;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.service.SensitiveDataService;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Instant;

/**
 * mafka消费者 说明文档 <link>https://km.sankuai.com/custom/onecloud/page/686788799</link>
 */
@Service
@Slf4j
public class KeemartOrderFinishTimeConsumer implements IMessageListener {

    // 订单状态枚举：60：已完成
    private static final Integer FINISHED_STATUS = 60;

    @Resource
    private UserAddressDao userAddressDao;

    @Resource
    private SensitiveDataService sensitiveDataService;

    @Override
    public ConsumeStatus recvMessage(MafkaMessage mafkaMessage, MessagetContext messagetContext) {
        log.info("receive msg:{} messagetContext:{}", mafkaMessage, messagetContext);
        try {
            JsonNode bodyJsonNode = Jsons.parseJsonNode((String) mafkaMessage.getBody());
            JsonNode sourceData = bodyJsonNode.get("sourceData");
            Long userId = sourceData.get("user_id").asLong();
            Long addressId = sourceData.get("address_id").asLong();
            Long finishTime = sourceData.get("finish_time").asLong();
            Integer status = sourceData.get("status").asInt();

            // status=60 表示订单完成，更新地址记录utime
            if (shouldProcess(status)) {
                processEvent(addressId, finishTime);
            }
            log.info("processed msg:{} messagetContext:{}", mafkaMessage, messagetContext);
            return ConsumeStatus.CONSUME_SUCCESS;
        } catch (Exception e) {
            log.error("process msg exception  msg:{} messagetContext:{}", mafkaMessage, messagetContext, e);
            return ConsumeStatus.RECONSUME_LATER;
        }
    }

    private boolean shouldProcess(Integer status) {
        if (status == null) {
            return false;
        }
        if (FINISHED_STATUS.equals(status)) {
            return true;
        }
        return false;
    }

    private void processEvent(Long addressId, Long finishTime) {
        UserAddress userAddress = new UserAddress();
        userAddress.setId(addressId);
        userAddress.setLastUseTime(finishTime);
        userAddressDao.updateByIdV2(userAddress);
    }


}