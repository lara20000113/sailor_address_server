package com.sankuai.sailortrade.address.server.remote;

import com.google.common.collect.Maps;
import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftClientProxy;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.meituan.i18n.constant.MRegion;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCityView;
import com.sankuai.sailorscm.fence.query.client.thrift.FenceQueryThriftService;
import com.sankuai.sailorscm.fence.query.client.thrift.FenceType;
import com.sankuai.sailorscm.fence.query.client.thrift.JudgeScene;
import com.sankuai.sailorscm.fence.query.client.thrift.dto.CoordinateDTO;
import com.sankuai.sailorscm.fence.query.client.thrift.param.InFenceBatchJudgeParam;
import com.sankuai.sailorscm.fence.query.client.thrift.param.InFenceJudgeParam;
import com.sankuai.sailorscm.fence.query.client.thrift.resp.BatchBooleanResp;
import com.sankuai.sailorscm.fence.query.client.thrift.resp.BooleanResp;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.constant.ThreadPoolConstant;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.utils.CatConstant;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.utils.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ZhengXu
 * @date 2023/6/5 11:30 上午
 */
@Slf4j
@Service
public class ScmRemoteService {

    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_sailorscm_fence_query}",
            filterByServiceName = true, timeout = 300)
    private FenceQueryThriftService fenceQueryThriftService;

    /**
     * 查询地址服务范围批量个数，最大支持20个
     */
    @ConfigValue(key = "query_fence_batch_size", defaultValue = "20")
    private int queryFenceBatchSize = 20;

    @ConfigValue(key = "query_fence_batch_wait_milSeconds", defaultValue = "500")
    private int queryFenceBatchWaitMilSeconds = 500;

    @Autowired
    private ConfigClient configClient;
    @Autowired
    private LbsRemoteService lbsRemoteService;

    /**
     * https://km.sankuai.com/collabpage/1693047865#id-3.3%20%E6%8E%A5%E5%8F%A3%E5%AE%9A%E4%B9%89%E5%88%97%E8%A1%A8
     * 判断坐标是否在服务范围内
     * 保存地址、getNearbyShop首页定位时使用-逆地址
     *
     * @param latitude
     * @param longitude
     * @return
     */
    public boolean judgeUserInService(String latitude, String longitude, Integer cityId, String region) {
        if (StringUtils.isBlank(latitude) || StringUtils.isBlank(longitude)) {
            return true;
        }
        InFenceJudgeParam request = new InFenceJudgeParam();

        CoordinateDTO coordinateDTO = new CoordinateDTO();
        coordinateDTO.setLatitude(Double.valueOf(latitude));
        coordinateDTO.setLongitude(Double.valueOf(longitude));

        request.setCoordinate(coordinateDTO);
        request.setFenceType(FenceType.SERVICE_SCOPE);
        request.setJudgeScene(JudgeScene.USER_COORDINATE);
        setCityRegion(request, cityId, region, latitude, longitude);

        try {
            log.info("ScmRemoteService.judgeUserInService [before isInFence] request={}", Jsons.writeToString(request));
            BooleanResp response = fenceQueryThriftService.isInFence(request);
            log.info("ScmRemoteService.judgeUserInService [after isInFence] request={} response={}", Jsons.writeToString(request), Jsons.writeToString(response));
            //默认为在服务范围内
            if (response == null || response.getCode() != 0) {
                return true;
            }
            return response.getData();
        } catch (Exception e) {
            log.error("ScmRemoteService.judgeUserInService [判断坐标是否在服务范围内异常] request={}", request, e);
            return true;
        }
    }

    /**
     * 根据地址查询在不在服务范围的地址id
     * 推荐地址、首页地址浮层、提单页地址列表会调用
     *
     * @param userAddressBos
     * @return
     */
    public List<Long> addressOutOfServiceBatch(List<UserAddressBo> userAddressBos, Integer cityId, String region, String latitude, String longitude) {
        if (CollectionUtils.isEmpty(userAddressBos)) {
            return Lists.newArrayList();
        }

        try {
            List<CoordinateDTO> coordinateDTOList = userAddressBos.stream()
                    .map(userAddressBo -> {
                        CoordinateDTO coordinateDTO = new CoordinateDTO();
                        coordinateDTO.setLatitude(NumberUtils.toDouble(userAddressBo.getLatitude()));
                        coordinateDTO.setLongitude(NumberUtils.toDouble(userAddressBo.getLongitude()));
                        return coordinateDTO;
                    }).collect(Collectors.toList());

            Map<CoordinateDTO, Boolean> totalRes = Maps.newConcurrentMap();
            // 批量异步请求并等待结果返回
            PageUtil.asyncPageAndWait(CollectionUtils.size(coordinateDTOList), queryFenceBatchSize,
                    ThreadPoolConstant.QUERY_FENCE_EXECUTOR_POOL, queryFenceBatchWaitMilSeconds,
                    (start, end) -> {
                        List<CoordinateDTO> sub = coordinateDTOList.subList(start, end);
                        totalRes.putAll(judgeUserInServiceBatch(sub, cityId, region, latitude, longitude));
                    });

            List<Long> outOfServiceRes = userAddressBos.stream()
                    .filter(userAddressBo -> {
                        CoordinateDTO coordinateDTO = new CoordinateDTO();
                        coordinateDTO.setLatitude(NumberUtils.toDouble(userAddressBo.getLatitude()));
                        coordinateDTO.setLongitude(NumberUtils.toDouble(userAddressBo.getLongitude()));
                        return totalRes.get(coordinateDTO) != null && !totalRes.get(coordinateDTO);
                    })
                    .map(UserAddressBo::getAddressId)
                    .collect(Collectors.toList());
            log.info("addressOutOfServiceBatch:{}", outOfServiceRes);
            return outOfServiceRes;
        } catch (Exception e) {
            log.info("addressOutOfServiceBatch error:", e);
            return Lists.newArrayList();
        }
    }

    /**
     * https://km.sankuai.com/collabpage/1693047865#id-3.3%20%E6%8E%A5%E5%8F%A3%E5%AE%9A%E4%B9%89%E5%88%97%E8%A1%A8
     * 批量判断坐标是否在服务范围内
     */
    public Map<CoordinateDTO, Boolean> judgeUserInServiceBatch(List<CoordinateDTO> coordinateDTOs, Integer cityId, String region, String latitude, String longitude) {
        if (CollectionUtils.isEmpty(coordinateDTOs)) {
            return Maps.newHashMap();
        }
        InFenceBatchJudgeParam request = new InFenceBatchJudgeParam();

        request.setCoordinateDTOList(coordinateDTOs);
        request.setFenceType(FenceType.SERVICE_SCOPE);
        request.setJudgeScene(JudgeScene.USER_COORDINATE);
        setInServiceBatchCityRegion(request, cityId, region, latitude, longitude);

        try {
            log.info("ScmRemoteService.judgeUserInService [before isInFence] request={}", Jsons.writeToString(request));
            BatchBooleanResp response = fenceQueryThriftService.isInFenceBatch(request);
            log.info("ScmRemoteService.judgeUserInService [after isInFence] request={} response={}", Jsons.writeToString(request), Jsons.writeToString(response));
            //默认在服务范围内
            if (response == null || response.getCode() != 0) {
                return Maps.newHashMap();
            }
            return response.getData();
        } catch (Exception e) {
            log.error("ScmRemoteService.judgeUserInService [判断坐标是否在服务范围内异常] request={}", request, e);
            return Maps.newHashMap();
        }
    }

    private void setCityRegion(InFenceJudgeParam request, Integer cityId, String region, String latitude, String longitude) {
        if (configClient.isI18nDegrade()) {
            return;
        }
        CatUtils.catMetric(CatConstant.TYPE_FENCE_COMMON_PARAM_HAVE_CITY_ID,String.valueOf(cityId != null),1, StringUtils.isNotBlank(region) ? region : ApiContextHelper.getCommonParam().getRegion());
        request.setRegion(region);
        if (cityId != null) {
            request.setCityId(cityId);
        } else {
            if (configClient.isI18nLbsCityDegrade()) {
                SailorCityView sailorCityView = lbsRemoteService.queryCityInfo(latitude, longitude);
                if (sailorCityView != null) {
                    int poiCityId = Math.toIntExact(sailorCityView.getCityId());
                    String poiRegion = getRegion(poiCityId);
                    request.setCityId(poiCityId);
                    request.setRegion(poiRegion);
                    log.error("ScmRemoteService.setCityRegion#degrade,cityId:{},latitude:{},longitude:{}", cityId, latitude, longitude);
                } else {
                    log.error("#ScmRemoteService.setCityRegion#sailorCityView is null");
                }
            } else {
                log.error("#ScmRemoteService.setCityRegion#cityId is null");
            }
        }
    }

    private void setInServiceBatchCityRegion(InFenceBatchJudgeParam request, Integer cityId, String region, String latitude, String longitude) {
        if (configClient.isI18nDegrade()) {
            return;
        }
        CatUtils.catMetric(CatConstant.TYPE_FENCE_COMMON_PARAM_HAVE_CITY_ID,String.valueOf(cityId != null),1, StringUtils.isNotBlank(region) ? region : ApiContextHelper.getCommonParam().getRegion());
        request.setRegion(region);
        if (cityId != null) {
            request.setCityId(cityId);
        } else {
            if (configClient.isI18nLbsCityDegrade()) {
                SailorCityView sailorCityView = lbsRemoteService.queryCityInfo(latitude, longitude);
                if (sailorCityView != null) {
                    int poiCityId = Math.toIntExact(sailorCityView.getCityId());
                    String poiRegion = getRegion(poiCityId);
                    request.setCityId(poiCityId);
                    request.setRegion(poiRegion);
                    log.error("ScmRemoteService.setInServiceBatchCityRegion#degrade,cityId:{},latitude:{},longitude:{}", cityId, latitude, longitude);
                } else {
                    log.error("#ScmRemoteService.setInServiceBatchCityRegion#sailorCityView is null");
                }
            } else {
                log.error("#ScmRemoteService.setInServiceBatchCityRegion#cityId is null");
            }
        }
    }

    private String getRegion(Integer cityId) {
        if(cityId==null) {
            log.error("ScmRemoteService.getDefaultRegion#cityId is null");
            return null;
        }
        String region=null;
        try {
            region = MRegion.getRegionByCityId(cityId);
        }catch (RuntimeException e) {
            log.error("ScmRemoteService.getDefaultRegion#region is null, cityId:{}", cityId);
        }
        return region;
    }
}
