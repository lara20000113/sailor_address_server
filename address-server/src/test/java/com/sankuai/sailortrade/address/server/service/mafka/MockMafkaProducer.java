package com.sankuai.sailortrade.address.server.service.mafka;

import com.meituan.mafka.client.producer.AsyncDelayProducerResult;
import com.meituan.mafka.client.producer.FutureCallback;
import com.meituan.mafka.client.producer.IDelayFutureCallback;
import com.meituan.mafka.client.producer.IProducerProcessor;
import com.meituan.mafka.client.producer.ProducerResult;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.UUID;

@Slf4j
public class MockMafkaProducer implements IProducerProcessor {

    @Override
    public ProducerResult sendMessage(Object o) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendMessage(UUID uuid, Object o) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendMessage(UUID uuid, Object o, Object o2) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendDelayMessage(Object o, long l) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendDelayMessage(Object o, long l, Object o2) throws Exception {
        return null;
    }

    @Override
    public AsyncDelayProducerResult sendAsyncDelayMessage(Object o, long l, IDelayFutureCallback iDelayFutureCallback) throws Exception {
        return null;
    }

    @Override
    public AsyncDelayProducerResult sendAsyncDelayMessage(Object o, long l, Object o2, IDelayFutureCallback iDelayFutureCallback) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendMessage(Object o, Object o2) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendMessage(Object o, Object o2, String s) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendMessages(List list) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendMessages(List list, Object o) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendAsyncMessage(Object o, FutureCallback futureCallback) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendAsyncMessage(UUID uuid, Object o, FutureCallback futureCallback) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendAsyncMessage(UUID uuid, Object o, Object o2, FutureCallback futureCallback) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendAsyncMessage(Object o, Object o2, FutureCallback futureCallback) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendAsyncMessage(Object o, Object o2, FutureCallback futureCallback, String s) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendMessageInTransaction(Object o, Object o2) throws Exception {
        return null;
    }

    @Override
    public ProducerResult sendMessageInTransaction(Object o, Object o2, Object o1) throws Exception {
        return null;
    }

    @Override
    public List<Integer> getPartitionList() throws IllegalStateException {
        return null;
    }

    @Override
    public void close() throws Exception {

    }
}
