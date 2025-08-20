package com.sankuai.sailortrade.address.server.remote;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.google.common.collect.Lists;
import com.google.gson.JsonObject;
import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftClientProxy;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.sailor.delivery.lbs.thrift.SailorCLbsThriftService;
import com.sankuai.sailor.delivery.lbs.thrift.SailorLbsCityThriftService;
import com.sankuai.sailor.delivery.lbs.thrift.SailorLbsUserThriftService;
import com.sankuai.sailor.delivery.lbs.thrift.constants.*;
import com.sankuai.sailor.delivery.lbs.thrift.exception.SailorLbsException;
import com.sankuai.sailor.delivery.lbs.thrift.vo.*;
import com.sankuai.sailor.delivery.lbs.thrift.vo.map.SailorMapGeoParam;
import com.sankuai.sailor.delivery.lbs.thrift.vo.map.SailorMapGeoResult;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.constant.ThreadPoolConstant;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.utils.CatConstant;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.ExceptionUtil;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import com.sankuai.sailortrade.utils.FlowUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


/**
 * @author : panzm
 * Created on 2023/1/4
 * https://km.sankuai.com/collabpage/1498720538
 */
@Slf4j
@Service
public class LbsRemoteService {
    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_sailordelivery_lbs_server}",
            filterByServiceName = true, timeout = 2000)
    private SailorLbsUserThriftService sailorLbsUserThriftService;

    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_sailordelivery_lbs_server}",
            filterByServiceName = true, timeout = 300)
    private SailorCLbsThriftService sailorCLbsThriftService;

    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_sailordelivery_lbs_server}",
            filterByServiceName = true, timeout = 200)
    private SailorLbsCityThriftService sailorLbsCityThriftService;

    // 批量过滤不在配送范围地址每批数量
    @ConfigValue(key = "filter_out_of_delivery_addresses_batch_size", defaultValue = "10")
    private int filterOutOfDeliveryAddressesBatchSize;

    // 执行批量过滤的地址数量阈值
    @ConfigValue(key = "filter_out_of_delivery_addresses_batch_threshold", defaultValue = "10")
    private int filterOutOfDeliveryAddressesBatchThreshold;

    @Resource
    private ScmRemoteService scmRemoteService;

    @Resource
    private ConfigClient configClient;


    /**
     * 获取不在商家配送范围内的地址
     * https://km.sankuai.com/collabpage/1498720538#id-2%E3%80%81%E7%94%A8%E6%88%B7%E9%85%8D%E9%80%81%E8%8C%83%E5%9B%B4
     *
     * @param shopId
     * @param userAddresses
     * @param latitude
     * @param longitude
     * @return
     */
    public Set<Long> filterOutOfDeliveryAreaLocation(Long shopId, List<UserAddressBo> userAddresses, String latitude, String longitude, Integer orderSource, Integer cityId, String region, ApiCommonParam apiCommonParam) {
        if (shopId == null || shopId <= 0 || CollectionUtils.isEmpty(userAddresses)) {
            return Collections.emptySet();
        }
        SailorCLbsInDeliveryAreaByPoiCoordinateRequest request = new SailorCLbsInDeliveryAreaByPoiCoordinateRequest();
        request.setShopIdList(Lists.newArrayList(shopId));

        final List<SailorCDeliveryLocation> locationList = Lists.transform(userAddresses,
                input -> {
                    SailorCDeliveryLocation wmCDeliveryLocation = new SailorCDeliveryLocation();
                    wmCDeliveryLocation.setId(input.getAddressId());
                    wmCDeliveryLocation.setLatitude(Double.valueOf(input.getLatitude()));
                    wmCDeliveryLocation.setLongitude(Double.valueOf(input.getLongitude()));
                    return wmCDeliveryLocation;
                });
        request.setLocationList(locationList);
        request.setLatitude(NumberUtils.toDouble(latitude));
        request.setLongitude(NumberUtils.toDouble(longitude));
        request.setCbaseBizFlagEnum(CbaseBizFlagEnum.FLAG_WAIMAI);
        request.setOrderSource(orderSource == null ? 0 : orderSource);
        ApiCommonParam commonParam = Objects.nonNull(apiCommonParam) ? apiCommonParam : ApiContextHelper.getCommonParam();
        SailorCUserInfo sailorCUserInfo = new SailorCUserInfo();
        sailorCUserInfo.setUserId(commonParam.getUserId());
        sailorCUserInfo.setUuid(commonParam.getUuid());
        sailorCUserInfo.setCType(commonParam.getClientType());
        sailorCUserInfo.setAppVersion(commonParam.getAppVersion());
        request.setWmUserInfo(sailorCUserInfo);
        //这个locale参数 代表业务所在国家  不同于i18n里的locale
        request.setLocale(SailorCLocale.LOCAL_ZH_HK);
        // needReason=false时，只返回在配送范围的商家
        request.setNeedReason(false);
        if (configClient.isTimeRangeSwitch()) {
            request.setCityId(Objects.nonNull(cityId) ? cityId.longValue() : 0L);
            request.setRegion(region);
        }
        try {
            log.info("filterInDeliveryAreaLocationByPoiListCoordinate request:{}", request);
            SailorCDeliveryAreaRelation sailorCDeliveryLocation = sailorLbsUserThriftService.filterInDeliveryAreaLocationByPoiListCoordinate(request);
            log.info("filterInDeliveryAreaLocationByPoiListCoordinate request:{} response:{}", request, sailorCDeliveryLocation);
            if (sailorCDeliveryLocation.getCode() != 0) {
                return Collections.emptySet();
            }
            Set<Long> inDeliveryAreaRelation = sailorCDeliveryLocation.getSailorDeliveryAreaRelationSet().stream()
                    .filter(location -> location.getCoordinateDeliveryAreaEnum().equals(CoordinateDeliveryAreaEnum.IN))
                    .map(location -> location.getId())
                    .collect(Collectors.toSet());
            return userAddresses.stream().filter(x -> !inDeliveryAreaRelation.contains(x.getAddressId()))
                    .map(x -> x.getAddressId())
                    .collect(Collectors.toSet());
        } catch (Exception e) {
            log.error("sailorCPoiThriftService exception. request:{} exception:{}", request, ExceptionUtil.getStackTrace(e));
            return Collections.emptySet();
        }
    }

    public Set<Long> batchFilterOutOfDeliveryAddresses(Long shopId, List<UserAddressBo> userAddresses, String latitude, String longitude, Integer orderSource, Integer cityId, String region) {
        if (shopId == null || shopId <= 0 || CollectionUtils.isEmpty(userAddresses)) {
            return Collections.emptySet();
        }

        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        // 地址数量少时不用线程池
        if (userAddresses.size() <= filterOutOfDeliveryAddressesBatchThreshold) {
            log.info("call_direct_filter_out_of_delivery_addresses, addresses_size:{}, region:{}", CollectionUtils.size(userAddresses), region);
            CatUtils.logCount("call_direct_filter_out_of_delivery_addresses_time", 1, commonParam.getRegion());
            return filterOutOfDeliveryAreaLocation(shopId, userAddresses, latitude, longitude, orderSource, cityId, region, commonParam);
        }

        List<CompletableFuture<Set<Long>>> futures = new ArrayList<>();

        for (int i = 0; i < userAddresses.size(); i += filterOutOfDeliveryAddressesBatchSize) {
            List<UserAddressBo> batchUserAddressBo = userAddresses.subList(i, Math.min(i + filterOutOfDeliveryAddressesBatchSize, userAddresses.size()));
            CompletableFuture<Set<Long>> future = CompletableFuture.supplyAsync(() ->
                            filterOutOfDeliveryAreaLocation(shopId, batchUserAddressBo, latitude, longitude, orderSource, cityId, region, commonParam),
                    ThreadPoolConstant.QUERY_OUT_OF_DELIVERY_EXECUTOR_POOL.getExecutor()
            );
            futures.add(future);
        }

        log.info("multi_thread_filter_out_of_delivery_addresses, addresses_size:{}, region:{}", CollectionUtils.size(userAddresses), region);
        CatUtils.logCount("multi_thread_filter_out_of_delivery_addresses_time", 1, commonParam.getRegion());
        Set<Long> result = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .flatMap(Set::stream)
                        .collect(Collectors.toSet()))
                .exceptionally(e -> {
                    log.error("Error in batchFilterOutOfDeliveryAreaLocation", e);
                    return Collections.emptySet();
                })
                .join();
        return result;
    }

    /**
     * https://km.sankuai.com/collabpage/1498720538#id-1%E3%80%81LBS%E5%95%86%E5%AE%B6%E5%8F%AC%E5%9B%9E%E6%8E%A5%E5%8F%A3
     * LBS商家召回，即判断是否有配送范围内的门店
     *
     * @param latitude
     * @param longitude
     * @return
     */
    public boolean hasDeliveryShopIds(String latitude, String longitude) {
        SailorCLbsQueryRequest request = new SailorCLbsQueryRequest();
        request.setLatitude(Double.valueOf(latitude));
        request.setLongitude(Double.valueOf(longitude));
        request.setBizSceneKeyCode(SailorCBizSceneKeyEnum.API_VERSION_CONTROL_FILTER);
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        request.setClientType(commonParam.getClientType());
        request.setAppVersion(commonParam.getAppVersion());
        Set<SailorCLbsDeliveryShopType> types = new HashSet<>();
        types.add(SailorCLbsDeliveryShopType.NORMAL);
        try {
            log.info("getDeliveryShopIds request:{}", request);
            SailorCLbsDeliveryShopIds sailorCLbsDeliveryShopIds = sailorCLbsThriftService.getDeliveryShopIds(request, types);
            log.info("getDeliveryShopIds request:{} response:{}", request, sailorCLbsDeliveryShopIds);
            if (sailorCLbsDeliveryShopIds == null || sailorCLbsDeliveryShopIds.getCode() != 0) {
                return true;
            }
            if (CollectionUtils.isEmpty(sailorCLbsDeliveryShopIds.getNormalShopList())) {
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("sailorCLbsThriftService.getDeliveryShopIds:{} exception:{}", request, ExceptionUtil.getStackTrace(e));
            return true;
        }
    }

    /**
     * https://km.sankuai.com/collabpage/1565615446
     * 判断经纬度是否在服务范围内
     *
     * @param latitude
     * @param longitude
     * @return
     */
    public boolean judgeUserInService(String latitude, String longitude, Integer cityId, String region) {
        boolean scmResult = true;
        Boolean masterSwitch = LionKeyEnum.JUDGE_USER_IN_SERVICE_CHANGE_MASTER_SWITCH.getBooleanValue();
        if (masterSwitch) {
            scmResult = scmRemoteService.judgeUserInService(latitude, longitude, cityId, region);

            CatUtils.catMetric(CatConstant.TYPE_JUDGE_IN_SERVICE_RESULT, String.valueOf(scmResult), 1, region);

            String uuid = Objects.isNull(ApiContextHelper.getCommonParam()) ? "" : ApiContextHelper.getCommonParam().getUuid();
            Integer grayRatio = LionKeyEnum.JUDGE_USER_IN_SERVICE_CHANGE_GRAY_RATIO.getIntegerValue();
            boolean gray = FlowUtil.judgeGrayByUuid(uuid, grayRatio);
            Boolean returnSwitch = LionKeyEnum.JUDGE_USER_IN_SERVICE_CHANGE_RETURN_SWITCH.getBooleanValue();
            if (returnSwitch && gray) {
                return scmResult;
            }
        }

        SailorCLbsQueryRequest request = new SailorCLbsQueryRequest();
        request.setLatitude(Double.valueOf(latitude));
        request.setLongitude(Double.valueOf(longitude));
        request.setBizSceneKeyCode(SailorCBizSceneKeyEnum.API_VERSION_CONTROL_FILTER);
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        request.setClientType(commonParam.getClientType());
        request.setAppVersion(commonParam.getAppVersion());
        Set<SailorCLbsDeliveryShopType> types = new HashSet<>();
        types.add(SailorCLbsDeliveryShopType.NORMAL);
        try {
            log.info("judgeUserInService request:{}", request);
            SailorCommonResponse<SailorCLbsInServiceResult> response = sailorCLbsThriftService.judgeUserInService(request);
            log.info("judgeUserInService request:{} response:{}", request, response);
            //默认为在服务范围内
            if (response == null || response.getCode() != 0 || response.getData() == null) {
                return true;
            }

            boolean lbsResult = response.getData().isUserInService();

            // 结果不一致打点
            if (masterSwitch && (scmResult != lbsResult)) {
                log.info("LbsRemoteService.judgeUserInService [服务范围校验结果不一致] latitude={} longitude={} scmResult={} lbsResult={}", latitude, longitude, scmResult, lbsResult);
                CatUtils.logCount(CatConstant.TYPE_JUDGE_IN_SERVICE_INCONSISTENT, region);
            }

            return lbsResult;
        } catch (Exception e) {
            log.error("sailorCLbsThriftService.judgeUserInService:{} exception:{}", request, ExceptionUtil.getStackTrace(e));
            return true;
        }
    }

    /**
     * https://km.sankuai.com/collabpage/1498720538#id-4%E3%80%81%E7%BB%8F%E7%BA%AC%E5%BA%A6%E5%85%B3%E8%81%94POI%EF%BC%88%E9%80%86%E5%9C%B0%E7%90%86%E7%BC%96%E7%A0%81%E6%8E%A5%E5%8F%A3%EF%BC%89
     * 经纬度关联POI（逆地理编码接口）
     *
     * @param latitude
     * @param longitude
     * @return
     */
    public SailorCLbsAddressSearchPois getPoiInfo(String latitude, String longitude) {
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        SailorCLbsAddressSearchRequest request = new SailorCLbsAddressSearchRequest();
        request.setLocation(longitude + "," + latitude);
        request.setKeyword("");
        request.setLocale(commonParam.getLocale());
        request.setRegion(commonParam.getRegion());

        request.setUuid(commonParam.getUuid());
        request.setUserId(commonParam.getUserId());
        request.setCType(commonParam.getClientType());
        request.setDType(commonParam.getDeviceType());
        //固定scene,String类型区别于其他接口的int类型
        request.setScene("2");
        request.setPageToken("");

        if (!configClient.isDegradeForMeituanPoi() && StringUtils.isNotBlank(commonParam.getCityId()) && Long.valueOf(commonParam.getCityId()) != null) {
            request.setCityId(Long.valueOf(commonParam.getCityId()));
        }
        try {
            log.info("queryNearbyAddress request:{}", request);
            SailorCLbsAddressSearchResponse sailorCLbsAddressSearchResponse = sailorLbsUserThriftService.queryNearbyAddress(request);
            log.info("queryNearbyAddress request:{} response:{}", request, sailorCLbsAddressSearchResponse);
            if (sailorCLbsAddressSearchResponse.getCode() != 0 || CollectionUtils.isEmpty(sailorCLbsAddressSearchResponse.getPois())) {
                return null;
            }
            //第一个是关联度最高的结果
            return sailorCLbsAddressSearchResponse.getPois().get(0);
        } catch (Exception e) {
            log.error("sailorLbsUserThriftService.queryNearbyAddress:{} exception:{}", request, ExceptionUtil.getStackTrace(e));
            return null;
        }
    }


    /**
     * https://km.sankuai.com/collabpage/1571399016
     * 根据经纬度获取城市id
     *
     * @param latitude
     * @param longitude
     * @return
     */
    public SailorCityView queryCityInfo(String latitude, String longitude) {
        if (StringUtils.isBlank(latitude) || StringUtils.isBlank(longitude)) {
            log.error("#LbsRemoteService.queryCityInfo#latitude or longitude is invalid, latitude:{},longitude:{}, commonParam:{}", latitude, longitude, ApiContextHelper.getCommonParam());
            return null;
        }
        SailorCityInfoQueryParam request = new SailorCityInfoQueryParam();
        request.setCountryId(0);
        request.setCityId(0);
        //注意这里传0代表入参只能是港澳台经纬度(传其他经纬度返回码为非0)   传23代表入参只能是大陆和港澳台的经纬度
        request.setMapFlag(0);

        SailorCoordinate sailorCoordinate = new SailorCoordinate();
        sailorCoordinate.setLat(Double.valueOf(latitude));
        sailorCoordinate.setLng(Double.valueOf(longitude));
        request.setSailorCoordinate(sailorCoordinate);
        try {
            log.info("sailorLbsCityThriftService.queryCityInfoV2 request:{}", request);
            SailorCityResult result = sailorLbsCityThriftService.queryCityInfoV2(request);
            log.info("sailorLbsCityThriftService.queryCityInfoV2 request:{} response:{}", request, result);
            if (result.getSuc() == 0) {
                return result.getCityView();
            }
        } catch (Exception e) {
            log.error("sailorLbsCityThriftService.queryCityInfoV2 request:{} exception:{}", request, ExceptionUtil.getStackTrace(e));
        }
        return null;
    }

    /**
     * https://km.sankuai.com/collabpage/1795430932
     * 地址反查校验接口
     *
     * @param userAddressBo
     */
    public SailorCommonResponse<SailorCLbsSearchFirstAddressView> verifyAddress(UserAddressBo userAddressBo, String region) throws SailorLbsException {
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        SailorCLbsSearchFirstAddressRequest request = new SailorCLbsSearchFirstAddressRequest();
        request.setLocale(commonParam.getLocale());
        Map<String, Object> extraInfos = Jsons.readFromString(userAddressBo.getExtra());
        request.setPlaceId(extraInfos.get("mapPoiId").toString());
        request.setKeyword(userAddressBo.getAddressName());
        //scene大厦反查1，街道反查2
        request.setScene(1);
        request.setLat(Double.valueOf(userAddressBo.getLatitude()));
        request.setLng(Double.valueOf(userAddressBo.getLongitude()));
        request.setRegion(region);
        return sailorLbsUserThriftService.searchFirstAddress(request);
    }

    public SailorCommonResponse<SailorCLbsSearchFirstAddressView> verifyAddressGccMega(UserAddressBo userAddressBo, String region) throws SailorLbsException {
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        SailorCLbsSearchFirstAddressRequest request = new SailorCLbsSearchFirstAddressRequest();
        request.setLocale(commonParam.getLocale());
        // 设置placeId
        try {
            Map<String, Object> extraInfos = Jsons.readFromString(userAddressBo.getExtra());
            if (extraInfos != null && extraInfos.containsKey("mapPoiId")) {
                request.setPlaceId(String.valueOf(extraInfos.get("mapPoiId")));
            } else {
                log.warn("mapPoiId not found in extra info for addressId={}", userAddressBo.getAddressId());
            }
        } catch (Exception e) {
            log.warn("Failed to parse extra info for addressId={}: {}", userAddressBo.getAddressId(), e.getMessage());
        }
        // 构建关键词
        String keyword = buildAddressKeyword(userAddressBo);
        request.setKeyword(keyword);
        //scene大厦反查1，街道反查2，用于日志，并不是只能选某一个反查
        request.setScene(2);
        request.setLat(Double.valueOf(userAddressBo.getLatitude()));
        request.setLng(Double.valueOf(userAddressBo.getLongitude()));
        request.setRegion(region);
        return sailorLbsUserThriftService.searchFirstAddress(request);
    }

    private String buildAddressKeyword(UserAddressBo userAddressBo) {
        if (StringUtils.isBlank(userAddressBo.getDetailsV2())) {
            log.warn("verifyAddressGccMega detailsV2 is missing for addressId={}", userAddressBo.getAddressId());
            return "";
        }

        try {
            JSONObject detailsV2Object = JSON.parseObject(userAddressBo.getDetailsV2());

            StringBuilder keyWordStrBu = new StringBuilder();
            for (String param : configClient.poiCheckRelatedParamsGCC) {
                String value = detailsV2Object.getString(param);
                if (StringUtils.isNotBlank(value)) {
                    keyWordStrBu.append(value);
                }
            }

            return keyWordStrBu.toString();
        } catch (Exception e) {
            log.warn("Failed to parse detailsV2 for addressId={}: {}", userAddressBo.getAddressId(), e.getMessage());
            return "";
        }
    }

    public SailorMapGeoResult getGeoAddress(SailorCLbsAddressSearchPois poi, String region) {
        if (ObjectUtils.isEmpty(poi)) {
            return null;
        }
        SailorMapGeoParam param = new SailorMapGeoParam();
        param.setLocale(poi.getLocation());
        param.setId(poi.getId());
        param.setSource(poi.getSource());
        param.setAddress(poi.getAddress());
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        param.setUserId(commonParam.getUserId());
        param.setUuid(commonParam.getUuid());
        param.setLocale(commonParam.getLocale());
        param.setScene(4);
        param.setRegion(region);
        SailorCommonResponse<SailorMapGeoResult> sailorCommonResponse = null;
        try {
            sailorCommonResponse = sailorLbsUserThriftService.getGeoAddress(param);
        } catch (SailorLbsException e) {
            log.error("getGeoAddress 接口异常，地址反查降级，SailorCLbsSearchFirstAddressView:{}", JSON.toJSONString(poi), e);
            return null;
        }
        if (sailorCommonResponse != null && sailorCommonResponse.getCode() == 0 && sailorCommonResponse.getData() != null &&
                sailorCommonResponse.getData().getPoi() != null) {
            return sailorCommonResponse.getData();
        }
        return null;
    }

    public List<Long> getShopIdByPolygon(String polygon) {
        PolygonShopParam param = new PolygonShopParam();
        param.setWktPolygon(polygon);
        try {
            SailorCommonResponse<SailorCLbsPointShopIds> response = sailorCLbsThriftService.getShopIdByPolygon(param);
            if (response == null || response.getCode() != 0 || response.getData() == null) {
                log.error("#LbsRemoteService.getShopIdByPolygon#failed, param:{}, response:{}", param, response);
                return Collections.emptyList();
            }
            return response.getData().getPoiIds();
        } catch (Exception e) {
            log.error("#LbsRemoteService.getShopIdByPolygon#exception, param:{}", param, e);
            return Collections.emptyList();
        }
    }
}
