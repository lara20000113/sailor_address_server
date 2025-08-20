package com.sankuai.sailortrade.address.server.utils;

import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;

import java.util.HashMap;
import java.util.Map;

/**
 * @author : panzm
 * Created on 2023/1/29
 */
public class CommonParamUtil {

    public static String getInternationalStr(){
        ApiCommonParam commonParam = ApiContextHelper.getCommonParam();
        Map<String,String> internationalMap = new HashMap<>();
        internationalMap.put("r", commonParam.getRegion());
        internationalMap.put("l", commonParam.getLocale());
        internationalMap.put("t", commonParam.getTimeZone());
        internationalMap.put("c", commonParam.getCityId());
        return Jsons.writeToString(internationalMap);
    }

    public static String getRegion(String internation) {
        Map<String, Object> map = Jsons.readFromString(internation);
        return (String) map.get("r");
    }
}
