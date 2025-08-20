package com.sankuai.sailortrade.address.server.validator;

import com.sankuai.sailortrade.address.client.user.request.*;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

import static cn.hutool.core.lang.Console.log;
import static com.google.common.base.Preconditions.checkArgument;

/**
 * @author : panzm
 * Created on 2023/1/2
 */
public class UserAddressValidator {
    public static void getUserAddressArgValidate(GetUserAddressRequest request) {
        checkArgument(Objects.nonNull(request), "");
        checkArgument(StringUtils.isNotBlank(request.getAddressId()), "");
    }

    public static void getAllAddressInUserRequestArgValidate(GetAllAddressInUserRequest request) {
        checkArgument(Objects.nonNull(request), "");
        checkArgument(Objects.nonNull(request.getScene()) && request.getScene() > 0, "");

    }

    public static void getAllAddressInUserRequestArgValidateV2(GetAllAddressInUserRequestV2 request) {
        checkArgument(Objects.nonNull(request), "");
        checkArgument(Objects.nonNull(request.getScene()) && request.getScene() > 0 && Objects.nonNull(request.getBizLine()), "");

    }

    public static void getRecommendAddressArgValidate(GetRecommendAddressRequest request) {
        checkArgument(Objects.nonNull(request), "");
        checkArgument(Objects.nonNull(request.getUserId()) && request.getUserId() > 0, "");
    }

    public static void relocationArgValidate(RelocationAddressRequest request) {
        checkArgument(StringUtils.isNotBlank(request.getUserLongitude()), "");
        checkArgument(StringUtils.isNotBlank(request.getUserLatitude()), "");
        checkArgument(Objects.nonNull(request.getBusinessCode()), "");
    }
}
