package com.sankuai.sailortrade.address.server.mafka.producer;

import com.alibaba.fastjson.JSON;
import com.dianping.cat.Cat;
import com.dianping.cat.message.Message;
import com.meituan.mafka.client.producer.AsyncProducerResult;
import com.meituan.mafka.client.producer.FutureCallback;
import com.meituan.mafka.client.producer.IProducerProcessor;
import com.sankuai.sailortrade.address.client.user.response.snapshot.CAddressHistorySyncResponse;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class CAddressHistorySyncResultProducer {
    @Resource
    private IProducerProcessor cAddressHistorySyncResultProcessor;

    public void sendMsg(CAddressHistorySyncResponse response) {
        try {
            String msgBody = Jsons.writeToString(response);
            log.info("CAddressHistorySyncResultProducer#sendMsg body {}", msgBody);
            Cat.logEvent("cAddressHistorySyncResultProducer", "send");
            cAddressHistorySyncResultProcessor.sendAsyncMessage(msgBody, new FutureCallback() {
                @Override
                public void onSuccess(AsyncProducerResult asyncProducerResult) {
                    Cat.logEvent("cAddressHistorySyncResultProducer.result", "success",
                            Message.SUCCESS, "msg=" + msgBody + ",result=" + JSON.toJSONString(asyncProducerResult));
                    log.info("#CAddressHistorySyncResultProducer.sendMessage#onSuccess,msg={}, result={}", msgBody, JSON.toJSONString(asyncProducerResult));
                }

                @Override
                public void onFailure(Throwable throwable) {
                    Cat.logEvent("cAddressHistorySyncResultProducer.result", "fail", Message.SUCCESS,
                            "msg=" + msgBody + ",throwable=" + throwable.getMessage());
                    log.error("#CAddressHistorySyncResultProducer.sendMessage#onFailure,msg={},", msgBody, throwable);
                }
            });
        } catch (Exception e) {
            log.info("#CAddressHistorySyncResultProducer.sendMessage#exception, response:{}", response, e);
        }
    }
}
