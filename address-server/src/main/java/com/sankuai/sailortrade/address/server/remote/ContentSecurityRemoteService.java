package com.sankuai.sailortrade.address.server.remote;
import com.sankuai.meituan.i18n.utils.AppKeyUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftClientProxy;
import com.sankuai.meituan.canyin.risk.virbius.thrift.iface.RiskVirbiusThriftServer;
import com.sankuai.meituan.canyin.risk.virbius.thrift.vo.RiskControlResult;
import com.sankuai.meituan.canyin.risk.virbius.thrift.vo.content.review.WaimaiRiskParams;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.utils.CatConstant;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.DateTimeUtil;
import com.sankuai.sailortrade.address.server.utils.ExceptionUtil;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 到家风控封装的保时洁接口 用于内容安审
 * https://km.sankuai.com/page/594747274
 *
 * @author : panzm
 * Created on 2023/1/4
 */
@Slf4j
@Service
public class ContentSecurityRemoteService {
    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_wmriskvirbius_oversea_virbiuspoi}",
            filterByServiceName = true, timeout = 550)
    private RiskVirbiusThriftServer.Iface riskVirbiusThriftServer;

    @Autowired
    private ConfigClient configClient;

    //保时洁datasource枚举值：美团点评c端用户
    public static final String DATA_SOURCE_C_USER = "2";
    public static final Integer USER_ID_SOURCE = 28;
    public static final Integer SERVICE_LINE = 7;


    final static int EVENT_ID = 444;
    final static int BUSINESS_LINE = 29;

    //调用失败认为通过
    public Map<String, Boolean> contentSecurity(Long userId, String region, Map<String, String> contentMap) {
        Map<String, Object> porscheParam = buildRiskInfoParam(userId, region, contentMap);
        String paramsJson = Jsons.writeToString(porscheParam);
        try {
            log.info("contentSecurity param:{}", porscheParam);
            RiskControlResult riskControlResult = riskVirbiusThriftServer.riskControl(EVENT_ID, BUSINESS_LINE, paramsJson);
            log.info("contentSecurity param:{} result:{}", porscheParam, riskControlResult);
            if (riskControlResult == null || riskControlResult.getCode() != 0) {
                return Collections.emptyMap();
            }
            if (riskControlResult.getRiskResultCode() == 0) {
                return Collections.emptyMap();
            }
            Map<String, Boolean> result = new HashMap<>();
            JsonNode statusNames = Jsons.parseJsonNode(riskControlResult.getExtra()).get("statusName");
            int size = statusNames.size();
            for (int i = 0; i < size; i++) {
                result.put(statusNames.get(i).get("name").asText(), true);
            }
            CatUtils.logCount(CatConstant.TYPE_CONTENT_INVALID, region);
            return result;
        } catch (Exception e) {
            log.error("riskControl exception. request:{} exception:{}", porscheParam, ExceptionUtil.getStackTrace(e));
            return Collections.emptyMap();
        }
    }

    private Map<String, Object> buildRiskInfoParam(Long userId, String region, Map<String, String> contentMap) {
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        Map<String, Object> porscheParam = new HashMap<>();
        porscheParam.put("templateId", 11);
        porscheParam.put("type", "11661");
        porscheParam.put("datasource", DATA_SOURCE_C_USER);
        porscheParam.put("userId", userId);
        porscheParam.put("source", USER_ID_SOURCE);
        porscheParam.put("datetime", DateTimeUtil.formatDateTimeToDateString(LocalDateTime.now()));
        porscheParam.put("transid", Instant.now().toEpochMilli());//每次送审请求事务的唯一标识，全局唯一，业务方负责维护
        porscheParam.put("bizId", Instant.now().toEpochMilli());//内容的标识 业务方可酌情定义，表示本次送审内容的唯一标识，如：图片ID，评价ID等。
        porscheParam.put("uuid", commonParam.getUuid());
        porscheParam.put("cx", "");//可以不传
        porscheParam.put("userIP", commonParam.getUserIp());
        porscheParam.put("businessType", 1);

        List<Map<String, String>> auditInfo = new ArrayList<>();
        contentMap.forEach((k, v) -> {
            Map<String, String> bodyItem = new HashMap<>();
            bodyItem.put("name", k);
            bodyItem.put("value", v);
            bodyItem.put("type", "1");
            auditInfo.add(bodyItem);
        });
        porscheParam.put("auditInfo", auditInfo);

        // 与language任传一个即可，都传则locale优先级高于language
        if (!configClient.isI18nDegrade()) {
            // 不降级才设置
            // 用于返回结果的文案语言
            porscheParam.put("locale", ApiContextHelper.getCommonParam().getLocale());
            porscheParam.put("region", getDefaultRegion(region));
        }else {
            porscheParam.put("language", castToLanguage(commonParam.getLocale()));
        }


        WaimaiRiskParams waimaiRiskParams = new WaimaiRiskParams();
        waimaiRiskParams.setIsIm(false);
        // 疑似按拦截处理
        waimaiRiskParams.setAmbiguousPass(false);
        waimaiRiskParams.setAppkey(AppKeyUtils.getFromApplicationYml("i18n_appkey_com_sankuai_sailortrade_address_server"));
        waimaiRiskParams.setTypeDesc("地址中的门牌号和收货人称呼");
        waimaiRiskParams.setServiceLine(SERVICE_LINE);
        waimaiRiskParams.setOversea(true);
        waimaiRiskParams.setSender_role(1001);
        waimaiRiskParams.setSender_id(userId);

        porscheParam.put("waimaiRiskParams", Jsons.writeToString(waimaiRiskParams));

        return porscheParam;
    }

    private String getDefaultRegion(String region) {
        if(StringUtils.isBlank(region)) {
            log.warn("#ContentSecurityRemoteService.getDefaultRegion#, region is null");
            return ApiContextHelper.getCommonParam().getRegion();
        }
        return region;
    }

    private int castToLanguage(String locale) {
        if ("zh".equals(locale)) {
            return 0;
        } else if ("zh-HK".equals(locale)) {
            return 1;
        } else if ("en".equals(locale)) {
            return 2;
        }
        return 1;
    }

}
