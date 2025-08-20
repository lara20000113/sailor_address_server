package com.sankuai.sailortrade.address.server.service;

import com.sankuai.sailortrade.address.client.user.response.GetUserAddressSchemaResponse;
import com.sankuai.sailortrade.address.server.bo.UserAddressDetailsV2;

import java.util.List;


public interface UserAddressSchemaService {
    GetUserAddressSchemaResponse getAllUserAddressSchema();

    String getUserAddressSchemaByRegion(String region);

    String getUserAddressSchemaByRegionAndStructType(String region, String structTypeStr);

    String formatAddress(UserAddressDetailsV2 detailsV2, String region, String structTypeStr, String templateName, String extra);

    String formatAddressForContentSecurity(UserAddressDetailsV2 detailsV2);

    boolean validateUserAddressDetailsV2JsonBySchema(String region, String structTypeStr, String userAddressDetailsV2Json, String extra);
}
