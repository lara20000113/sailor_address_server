package com.sankuai.sailortrade.address.server.mafka.producer;

import com.alibaba.fastjson.JSON;
import com.dianping.cat.Cat;
import com.meituan.mafka.client.producer.AsyncProducerResult;
import com.meituan.mafka.client.producer.FutureCallback;
import com.meituan.mafka.client.producer.IProducerProcessor;
import com.sankuai.sailortrade.address.client.user.response.snapshot.DAddressHistorySyncResponse;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class DAddressHistorySyncResultProducer {
    @Resource
    private IProducerProcessor dAddressHistorySyncResultProcessor;

    public void sendMsg(DAddressHistorySyncResponse response) {
        try {
            String msgBody = Jsons.writeToString(response);
            log.info("#DAddressHistorySyncResultProducer.sendMessage#msg={}", msgBody);
            Cat.logEvent("dAddressHistorySyncResultProducer", "send");
            dAddressHistorySyncResultProcessor.sendAsyncMessage(msgBody, new FutureCallback() {
                @Override
                public void onSuccess(AsyncProducerResult asyncProducerResult) {
                    Cat.logEvent("dAddressHistorySyncResultProducer.result", "success");
                    log.info("#DAddressHistorySyncResultProducer.sendMessage#onSuccess,msg={}, result={}", msgBody, JSON.toJSONString(asyncProducerResult));
                }

                @Override
                public void onFailure(Throwable throwable) {
                    Cat.logEvent("dAddressHistorySyncResultProducer.result", "fail");
                    log.error("#DAddressHistorySyncResultProducer.sendMessage#onFailure,msg={},", msgBody, throwable);
                }
            });
        } catch (Exception e) {
            log.info("#DAddressHistorySyncResultProducer.sendMessage#exception, response:{}", response, e);
        }
    }
}
