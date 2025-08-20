package com.sankuai.sailortrade.address.server.utils;
import com.sankuai.meituan.i18n.utils.AppKeyUtils;

import com.dianping.lion.client.ConfigRepository;
import com.dianping.lion.client.Lion;

import java.util.List;
import java.util.Map;

/**
 * @author ZhengXu
 * @date 2023/3/2 3:26 下午
 */
public class LionUtils {

    private final static ConfigRepository lionClient;
    private static final String APP_KEY = AppKeyUtils.getFromApplicationYml("i18n_appkey_com_sankuai_sailortrade_address_server");

    static {
        lionClient = Lion.getConfigRepository(APP_KEY);
    }

    public static String getValue(String key) {
        return lionClient.get(key);
    }

    public static String getValue(String key, String defaultValue) {
        return lionClient.get(key, defaultValue);
    }

    public static Integer getIntegerValue(String key) {
        return Integer.valueOf(getValue(key));
    }

    public static Integer getIntegerValue(String key, String defaultValue) {
        return Integer.valueOf(getValue(key, defaultValue));
    }

    /**
     * 获取boolean类型的配置
     *
     * @param key
     * @return
     */
    public static boolean getBooleanValueStr(String key) {
        return Boolean.parseBoolean(getValue(key, Boolean.FALSE.toString()));
    }
    public static Boolean getBooleanValue(String key, String defaultValue) {
        return lionClient.getBooleanValue(key, Boolean.valueOf(defaultValue));
    }

    public static Boolean getBooleanValue(String key) {
        return lionClient.getBooleanValue(key, Boolean.FALSE);
    }

    /**
     * 获取某场景下某方法st环境的索引，Lion配置格式Map<String,Map<String,String>,第一层key为source代表场景，第二层Map key为方法名，value为索引
     *
     * @param key
     * @param
     * @return
     */
    public static Map<String, String> getMapValue(String key) {
        return lionClient.getMap(key);
    }

    public static List<String> getListValue(String key) {
        return lionClient.getList(key);
    }

    public static <T> List<T> getListValue(String key, Class<T> clazz) {
        return lionClient.getList(key, clazz);
    }

    public static Double getDoubleValue(String key, Double defaultValue) {
        return lionClient.getDoubleValue(key, defaultValue);
    }

}
