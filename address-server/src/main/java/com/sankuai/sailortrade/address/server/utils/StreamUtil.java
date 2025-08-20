package com.sankuai.sailortrade.address.server.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * @author : panzm
 * Created on 2023/3/31
 */
public class StreamUtil {

    public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    public static <T> Predicate<T> distinctByKeyIgnoreEmptyStr(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> {
            Object key = keyExtractor.apply(t);
            if ("".equals(key)) {
                return true; // 当key为空字符串时，直接返回true，表示通过去重
            }
            return seen.putIfAbsent(key, Boolean.TRUE) == null; // 其他情况下，进行去重判断
        };
    }
}
