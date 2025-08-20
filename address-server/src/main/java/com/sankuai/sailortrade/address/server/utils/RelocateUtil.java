package com.sankuai.sailortrade.address.server.utils;

import com.sankuai.sailortrade.address.client.user.request.RelocationAddressRequest;
import com.sankuai.sailortrade.address.client.user.response.RelocationAddressResponse;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.util.LBSUtil;

public class RelocateUtil {

    public static RelocationAddressResponse buildResp(RelocationAddressRequest request) {
        RelocationAddressResponse response = new RelocationAddressResponse();
        response.setBusinessCode(request.getBusinessCode());
        response.setAb(request.getAb());
        response.setRegion(ApiContextHelper.getCommonParam().getRegion());
        return response;
    }

    // check if the 2 lbs are same (dis <= same_dist)
    public static boolean isSameLbs(double srcLatitude, double srcLongitude, double desLatitude, double addrLongitude, double same_dist) {
        // fast approximate if lbs distance is greater than expectation via Latitude (纬度偏移量比较大)
        ApproximateGreaterThanDistance approximateGtDistance = new ApproximateGreaterThanDistance(srcLatitude, same_dist);
        if (!approximateGtDistance.isGreaterThanDistance(srcLatitude, srcLongitude, desLatitude, addrLongitude)) {
            double dis = LBSUtil.getPolylineDistance(srcLongitude, srcLatitude, addrLongitude, desLatitude);
            return dis <= same_dist;
        }
        return false;
    }

    public static boolean isABTestNeedSearchBestAddr(RelocationAddressRequest request) {
        return request.getAb() == 2;
    }
}
