package com.sankuai.sailortrade.address.server.constant;

import com.dianping.rhino.Rhino;
import com.dianping.rhino.threadpool.DefaultThreadPoolProperties;
import com.dianping.rhino.threadpool.ThreadPool;
import com.meituan.xframe.threadpool.client.thread.ExecutorWrapper;

import java.util.concurrent.ExecutorService;

/**
 * @author ZhengXu
 * @date 2/15/23 5:19 PM
 */
public interface ThreadPoolConstant {

    /**
     * 地址服务默认线程池
     */
    ExecutorService DEFAULT_THREAD_POOL = ExecutorWrapper.newThreadPoolExecutor("default-pool");

    /**
     * 地址查询是否在服务范围线程池
     */
    ExecutorService QUERY_FENCE_EXECUTOR_POOL =
            ExecutorWrapper.newThreadPoolExecutor("query_fence_pool");

    /**
     * token化数据修复线程池
     */
    ExecutorService SENSITIVE_TOKEN_DATA_FIX =
            ExecutorWrapper.newThreadPoolExecutor("sensitive_token_data_fix");

    /**
     * 地址查询是否在配送范围线程池
     */
    ThreadPool QUERY_OUT_OF_DELIVERY_EXECUTOR_POOL =
            Rhino.newThreadPool("query_out_of_delivery_pool", DefaultThreadPoolProperties.Setter().withCoreSize(10).withMaxSize(20));

    ThreadPool AUDIT_IMG_EXECUTOR_POOL = Rhino.newThreadPool("audit_img_pool", DefaultThreadPoolProperties.Setter().withCoreSize(10).withMaxSize(64));
    ThreadPool SELECT_POINT_DIFF_EXECUTOR_POOL = Rhino.newThreadPool("select_point_diff_pool", DefaultThreadPoolProperties.Setter().withCoreSize(2).withMaxSize(10));
    ThreadPool USER_ADDRESS_SNAPSHOT_THREAD_POOL = Rhino.newThreadPool("user_address_snapshot_pool", DefaultThreadPoolProperties.Setter().withCoreSize(32).withMaxSize(64));

}
