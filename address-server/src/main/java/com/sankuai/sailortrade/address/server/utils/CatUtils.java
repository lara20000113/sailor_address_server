package com.sankuai.sailortrade.address.server.utils;

import com.dianping.cat.Cat;
import com.google.common.collect.Maps;
import com.sankuai.meituan.i18n.utils.I18nRaptorUtil;
import com.sankuai.sailortrade.address.client.user.request.RelocationAddressRequest;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.client.user.response.RelocationAddressResponse;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author : panzm
 * Created on 2023/3/18
 */
@Slf4j
public class CatUtils {
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_ERROR = "ERROR";
    public static final String STATUS_EXCEPTION = "EXCEPTION";

    public static final String ADDRESS_SAVE = "address.save";
    public static final String SHOP_ADDRESS_QUERY = "shop_address_query";


    public static void logCount(String type, String region) {
        I18nRaptorUtil.reportCount(type, null, 1, region);
    }

    /**
     * 自定义监控采点
     */
    public static void catMetric(String type, String name, int cnt) {
        Map<String, String> map = Maps.newHashMap();
        map.put("name", name);
        Cat.logMetricForCount(type, cnt, map);
    }

    public static void catMetric(String type, String name, int cnt, String region) {
        Map<String, String> map = Maps.newHashMap();
        map.put("name", name);
        I18nRaptorUtil.reportCount(type, map, cnt, region);
    }

    public static void reportSaveOrUpdateUserAddressV2(String metricName, SaveOrUpdateUserAddressRequest request) {
        Map<String, String> tags = new HashMap<>();
        Optional.ofNullable(request.getUserAddress())
                .ifPresent(userAddress -> tags.put("StructType", String.valueOf(userAddress.getStructType())));
        tags.put("SaveScene", String.valueOf(request.getSaveScene()));
        tags.put("OperateType", String.valueOf(request.getOperateType()));
        tags.put("BizLine", Optional.ofNullable(request.getBizLine()).orElse("unknownBizLine"));

        String region = ApiContextHelper.getCommonParam().getRegion();

        String cityIdStr = Optional.ofNullable(ApiContextHelper.getCommonParam())
                .map(ApiCommonParam::getCityId)
                .filter(cityId -> !cityId.isEmpty())
                .orElse("0");

        int cityId = 0;
        try {
            cityId = Integer.parseInt(cityIdStr);
        } catch (Exception e) {
            log.error("cityId to int error, cityIdStr:{}", cityIdStr);
        }
        tags.put("CityId", String.valueOf(cityId));
        I18nRaptorUtil.reportCount(metricName, tags, 1, region, cityId);
    }

    public static void reportGetAllAddressInUserV2(String metricName, String scene, String bizLine) {
        Map<String, String> tags = new HashMap<>();
        tags.put("Scene", Optional.ofNullable(scene).orElse("unknownScene"));
        tags.put("BizLine", Optional.ofNullable(bizLine).orElse("unknownBizLine"));

        String region = ApiContextHelper.getCommonParam().getRegion();

        String cityIdStr = Optional.ofNullable(ApiContextHelper.getCommonParam())
                .map(ApiCommonParam::getCityId)
                .filter(cityId -> !cityId.isEmpty())
                .orElse("0");

        int cityId = 0;
        try {
            cityId = Integer.parseInt(cityIdStr);
        } catch (Exception e) {
            log.error("cityId to int error, cityIdStr:{}", cityIdStr);
        }
        tags.put("CityId", String.valueOf(cityId));
        I18nRaptorUtil.reportCount(metricName, tags, 1, region, cityId);
    }

    public static void reportPopUpDataV2(String metricName, Integer scene) {
        Map<String, String> tags = new HashMap<>();
        tags.put("Scene", Optional.ofNullable(String.valueOf(scene)).orElse("unknownScene"));

        String region = ApiContextHelper.getCommonParam().getRegion();

        String cityIdStr = Optional.ofNullable(ApiContextHelper.getCommonParam())
                .map(ApiCommonParam::getCityId)
                .filter(cityId -> !cityId.isEmpty())
                .orElse("0");

        int cityId = 0;
        try {
            cityId = Integer.parseInt(cityIdStr);
        } catch (Exception e) {
            log.error("cityId to int error, cityIdStr:{}", cityIdStr);
        }
        tags.put("CityId", String.valueOf(cityId));
        I18nRaptorUtil.reportCount(metricName, tags, 1, region, cityId);
    }

    public static void reportRecommendAddress(String metricName) {
        Map<String, String> tags = new HashMap<>();

        String region = ApiContextHelper.getCommonParam().getRegion();

        String cityIdStr = Optional.ofNullable(ApiContextHelper.getCommonParam())
                .map(ApiCommonParam::getCityId)
                .filter(cityId -> !cityId.isEmpty())
                .orElse("0");

        int cityId = 0;
        try {
            cityId = Integer.parseInt(cityIdStr);
        } catch (Exception e) {
            log.error("cityId to int error, cityIdStr:{}", cityIdStr);
        }
        tags.put("CityId", String.valueOf(cityId));
        I18nRaptorUtil.reportCount(metricName, tags, 1, region, cityId);
    }


    public static void reportSaveAddress(ApiCommonParam param) {
        Map<String, String> tags = new HashMap<>();
        tags.put("locale", param.getLocale());
        tags.put("region", param.getRegion());
        tags.put("appVersion", param.getAppVersion());
        tags.put("clientType", param.getClientType());
        Cat.logMetricForCount("save_address_rl", 1, tags);
    }

    public static void logCount(String type, int count) {
        Cat.logMetricForCount(type, count);
    }

    public static void logCount(String type, int count, String region) {
        I18nRaptorUtil.reportCount(type, null, count, region);
    }


    public static void logEvent(String type, String name) {
        Cat.logEvent(type, name);
    }

    public static void batchLogEvent(String type, String name, int cnt, int err) {
        Cat.logBatchEvent(type, name, cnt, err);
    }

    public static void logSuccess(String type) {
        Cat.logEvent(type, STATUS_SUCCESS);
    }

    public static void logError(String type) {
        Cat.logEvent(type, STATUS_ERROR);
    }

    public static void logException(String type, Throwable t) {
        Cat.logEvent(type, STATUS_EXCEPTION);
        if (t != null) {
            Cat.logError(type, t);
        }
    }

    public static void monitorCheckPhone(String name, boolean result) {
        Cat.logBatchEvent(ADDRESS_SAVE, name, 1, result ? 0 : 1);
    }

    public static void monitorCheckPhone(String name, boolean result, String region) {
        I18nRaptorUtil.logBatchEvent(ADDRESS_SAVE, name, 1, result ? 0 : 1, region);
    }

    public static void monitorLogBatchEvent(String type, String name, int count, int error, String region) {
        I18nRaptorUtil.logBatchEvent(type, name, count, error, region);
    }

    public static void catRelocateEntry(RelocationAddressRequest request) {
        Map<String, String> tags = new HashMap<>();
        tags.put("param_validation", request.getUserLatitude() != null ? "1" : "0");
        tags.put("businessCode", request.getBusinessCode().toString());
        tags.put("ab",request.getAb().toString());
        tags.put("bundleVersion", request.getBundleVersion());
        Cat.logMetricForCount("relocate_entry", 1, tags);
    }
    public static void catRelocateExit(RelocationAddressResponse response) {
        Map<String, String> tags = new HashMap<>();
        tags.put("is_same_addr", Boolean.TRUE.equals(response.getIsSameAddress()) ? "1" : "0");
        tags.put("region", response.getRegion());
        tags.put("msg", response.getExtMsg());
        tags.put("has_data", response.getUserAddressDto() != null ?  response.getUserAddressDto().getAddressId().toString() : "0");
        Cat.logMetricForCount("relocate_exit", 1, tags);
    }

}
