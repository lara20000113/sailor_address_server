package com.sankuai.sailortrade.address.server.mafka.consumer;

import com.meituan.mafka.client.consumer.ConsumeStatus;
import com.meituan.mafka.client.consumer.IMessageListener;
import com.meituan.mafka.client.message.MafkaMessage;
import com.meituan.mafka.client.message.MessagetContext;
import com.sankuai.sailortrade.address.client.user.dto.DAddressHistoryDto;
import com.sankuai.sailortrade.address.server.task.once.DAddressHistorySyncJob;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DAddressHistorySyncConsumer implements IMessageListener {
    @Autowired
    private DAddressHistorySyncJob dAddressHistorySyncJob;

    @Override
    public ConsumeStatus recvMessage(MafkaMessage message, MessagetContext context) {
        String body = (String) message.getBody();
        try {
            log.info("DAddressHistorySyncConsumer recvMessage: {}", body);
            DAddressHistoryDto dAddressHistoryDto = Jsons.parse(body, DAddressHistoryDto.class);
            dAddressHistorySyncJob.syncDAddressHistoryToSnapshot(dAddressHistoryDto);
        } catch (Exception e) {
            log.error("#DAddressHistorySyncConsumer.recvMessage#error,body={}", body, e);
            return ConsumeStatus.RECONSUME_LATER;
        }

        return ConsumeStatus.CONSUME_SUCCESS;
    }
}
