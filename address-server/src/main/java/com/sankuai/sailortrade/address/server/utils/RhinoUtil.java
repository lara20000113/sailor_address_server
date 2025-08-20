package com.sankuai.sailortrade.address.server.utils;

import com.dianping.rhino.Rhino;
import com.dianping.rhino.onelimiter.LimitResult;
import com.dianping.rhino.onelimiter.OneLimiter;

import java.util.Map;
public class RhinoUtil {
    /**
     * 使用默认的RhinoKey（rhino-one-limiter）初始化限流器
     */
    private static final OneLimiter LIMITER = Rhino.newOneLimiter();


    /**
     * 判断是否被限流
     * @param entrance
     * @return
     * true 未被限流
     * false 已被限流
     */
    public static boolean isPass(String entrance) {
        LimitResult limitResult = LIMITER.run(entrance);
        return limitResult.isPass();
    }

    /**
     * 根据参数判断是否被限流
     * @param entrance
     * @param params
     * @return
     */
    public static boolean isPass(String entrance, Map<String, String> params) {
        LimitResult limitResult = LIMITER.run(entrance, params);
        return limitResult.isPass();
    }
}

