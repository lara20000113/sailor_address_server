package com.sankuai.sailortrade.address.server.cache;

import com.dianping.squirrel.common.util.CollectionUtils;
import com.sankuai.sailortrade.address.server.exception.AddressKvException;
import com.taobao.tair3.client.Result;
import com.taobao.tair3.client.ResultMap;
import com.taobao.tair3.client.TairClient;
import com.taobao.tair3.client.error.TairFlowLimit;
import com.taobao.tair3.client.error.TairRpcError;
import com.taobao.tair3.client.error.TairTimeout;
import com.taobao.tair3.client.impl.MultiTairClient;
import com.taobao.tair3.client.util.ByteArray;
import com.taobao.tair3.client.util.HessianSerializer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class AddressTairClient<T> {

    @Autowired
    private MultiTairClient multiTairClient;

    public Map<T, byte[]> mgetRawBytesFromTair(List<T> keys, short area, TairClient.TairOption tairOption) throws AddressKvException {

        Map<T, byte[]> resultMap = new HashMap<>(keys.size());
        if (CollectionUtils.isEmpty(keys)) {
            return resultMap;
        }
        try {
            ArrayList<byte[]> byteKeys = new ArrayList<>(keys.size());
            for (T key : keys) {
                byteKeys.add(HessianSerializer.serialize(key));
            }
            ResultMap<ByteArray, Result<byte[]>> result = multiTairClient.batchGet(area, byteKeys, tairOption);
            if (result.getResult() == null || result.getResult().isEmpty()) {
                return resultMap;
            }
            if (!Result.ResultCode.OK.equals(result.getCode()) && !Result.ResultCode.PART_OK.equals(result.getCode()) && !Result.ResultCode.NOTEXISTS.equals(result.getCode())) {
                log.error("#AddressTairClient.mgetRawBytes# result code:" + result.getCode().toString());
                throw new AddressKvException(result.getCode().toString());
            }
            Map<ByteArray, Result<byte[]>> map = result.getResult();
            for (ByteArray byteArray : map.keySet()) {
                Result<byte[]> rvalue = map.get(byteArray);
                if (rvalue != null && rvalue.getResult() != null) {
                    T key = HessianSerializer.deserialize(byteArray.getBytes());
                    resultMap.put(key, rvalue.getResult());
                }
            }
            return resultMap;
        } catch (Exception e) {
            log.error("#AddressTairClient.mgetRawBytes# error", e);
            throw new AddressKvException(e);
        }
    }

    public void batchPut(short area, Map<ByteArray, byte[]> kv, TairClient.TairOption tairOption) {
        if (CollectionUtils.isEmpty(kv)) {
            return;
        }
        try {
            multiTairClient.batchPut(area, kv, tairOption);
        } catch (Exception e) {
            log.error("#AddressTairClient.batchPut#exception", e);
        }
    }

    public void batGetCount(short area, List<byte[]> keys, TairClient.TairOption tairOption) {
        try {
            multiTairClient.batchGetCount(area, keys, tairOption);
        } catch (Exception e) {
            log.error("#AddressTairClient.batchGetCount#exception", e);
        }
    }

    public void delete(short area, byte[] key, TairClient.TairOption tairOption) {
        try {
            multiTairClient.delete(area, key, tairOption);
        } catch (Exception e) {
            log.error("#AddressTairClient.delete#exception", e);
        }
    }
}
