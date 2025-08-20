package com.sankuai.sailortrade.address.server.utils;

import com.dianping.lion.client.Lion;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import com.sankuai.sailortrade.gray.GrayUtils;
import com.sankuai.sailortrade.gray.RequestParam;

import java.util.concurrent.ThreadLocalRandom;

public class GrayUtilHelper {

    private static final String DELIVERY_FEEDBACK_2 = "delivery_feedback_2";

    public static boolean supportSms0117() {

        if (Lion.getConfigRepository().getBooleanValue(DELIVERY_FEEDBACK_2 + "_degrade_switch", true)) {
            return false;
        }

        return GrayUtils.gray(DELIVERY_FEEDBACK_2, buildRequestParam(ApiContextHelper.getCommonParam()));
    }

    public static RequestParam buildRequestParam(ApiCommonParam commonParam) {
        RequestParam requestParam = new RequestParam();
        requestParam.setUserId(commonParam.getUserId());
        requestParam.setUuid(commonParam.getUuid());
        return requestParam;
    }

    public static boolean isGray(int threshold) {
        int random = ThreadLocalRandom.current().nextInt(100);
        return random < threshold;
    }

}
