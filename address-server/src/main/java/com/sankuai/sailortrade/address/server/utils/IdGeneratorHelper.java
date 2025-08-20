package com.sankuai.sailortrade.address.server.utils;

import com.dianping.cat.util.MtraceTracer;
import com.sankuai.inf.leaf.thrift.IDGen;
import com.sankuai.inf.leaf.thrift.Result;
import com.sankuai.inf.leaf.thrift.Status;
import com.sankuai.sailortrade.address.server.mcc.GraySwitchConfig;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class IdGeneratorHelper {

    @Autowired
    private  IDGen.Iface idGen;
    private static final int INVOKE_RETRY_TIME = 5;

    private static final String LEAF_KEY = "sailor.address.snapshotcode";

    private static final String SNOWFLAKE_LEAF_KEY = "sailor.address.snapshotcode.snowflake";
    private static final int REFILL_THRESHOLD = 30;
    private final Queue<Long> idCache = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean isFillingCache = new AtomicBoolean(false);

    public String generateId() throws TException {
        String userId = MtraceTracer.getContext("userId");
        if(Objects.nonNull(userId) && GraySwitchConfig.LEAF_ID_BATCH_GENERATOR_GRAY_SWITCH.canShowNewBizEntryByThousand(Long.valueOf(userId))) {
            return String.valueOf(nextIdByCache());
        }
        return String.valueOf(nextId(LEAF_KEY));
    }

    /**
     * 从缓存获取ID
     */
    private long nextIdByCache() throws TException {
        // 检查并填充缓存
        if ((idCache.isEmpty() || idCache.size() < REFILL_THRESHOLD)
                && isFillingCache.compareAndSet(false, true)) {
            try {
                if (idCache.isEmpty() || idCache.size() < REFILL_THRESHOLD) {
                    fillCache(idCache);
                }
            } finally {
                isFillingCache.set(false);
            }
        }

        Long id = idCache.poll();
        if (id == null) {
            // 如果缓存为空，用单snowflake id生成方式替代
            return snowFlakeNextId(SNOWFLAKE_LEAF_KEY);
        }
        return id;
    }

    /**
     * 填充缓存
     */
    private void fillCache(Queue<Long> idCache) throws TException {
        int retryTime = 0;
        while (++retryTime <= INVOKE_RETRY_TIME) {
            try {
                List<Result> resultList = idGen.getSnowFlakeBatch(SNOWFLAKE_LEAF_KEY, 100);
                if (resultList == null) {
                    throw new RuntimeException("leaf id生成异常, resultList is null");
                }
                for (Result result : resultList) {
                    if (Status.SUCCESS.equals(result.getStatus())) {
                        idCache.add(result.getId());
                    } else {
                        throw new RuntimeException("leaf id生成异常, 异常码:" + result.getId());
                    }
                }
                break; // 成功获取到id，跳出重试循环
            } catch (TException e) {
                if (e.getMessage() != null && e.getMessage().contains("timeout")) {
                    continue;
                }
                if ((e.getMessage() != null && !e.getMessage().contains("timeout"))
                        || retryTime >= INVOKE_RETRY_TIME) {
                    throw e;
                }
            }
        }
        if (idCache.isEmpty()) {
            throw new RuntimeException("leaf id生成错误");
        }
    }

    /**
     * 使用雪花算法获取id,超时将进行重试
     * 注意！调用的是idGen.getSnowFlake(leafkey)
     */
    public long snowFlakeNextId(String leafkey) throws TException {
        int retryTime = 0;
        while (++retryTime <= INVOKE_RETRY_TIME) {
            try {
                Result result = idGen.getSnowFlake(leafkey) ;
                if (Status.SUCCESS.equals(result.getStatus())) {
                    return result.getId();
                } else {
                    throw new RuntimeException("leaf id生成异常, 异常码:" + result.getId());
                }
            } catch (TException e) {
                if (e.getMessage() != null && e.getMessage().contains("timeout")) {
                    continue;
                }
                //非超时异常，或因超时重试达到最大重试次数
                if ((e.getMessage() != null && !e.getMessage().contains("timeout")) || retryTime >= INVOKE_RETRY_TIME) {
                    throw e;
                }
            }
        }
        throw new RuntimeException("leaf id生成错误");
    }


    /**
     * 使用leaf号段模式获取id,超时将进行重试
     * 注意！调用的是idGen.get(leafkey)
     */
    public long nextId(String leafkey) throws TException {
        int retryTime = 0;
        while (++retryTime <= INVOKE_RETRY_TIME) {
            try {
                Result result = idGen.get(leafkey);
                if (Status.SUCCESS.equals(result.getStatus())) {
                    return result.getId();
                } else {
                    throw new RuntimeException("leaf id生成异常, 异常码:" + result.getId());
                }
            } catch (TException e) {
                if (e.getMessage() != null && e.getMessage().contains("timeout")) {
                    continue;
                }
                //非超时异常，或因超时重试达到最大重试次数
                if ((e.getMessage() != null && !e.getMessage().contains("timeout")) || retryTime >= INVOKE_RETRY_TIME) {
                    throw e;
                }
            }
        }
        throw new RuntimeException("leaf id生成错误");
    }
}
