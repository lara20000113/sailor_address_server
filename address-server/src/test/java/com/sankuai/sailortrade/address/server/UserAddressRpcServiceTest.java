package com.sankuai.sailortrade.address.server;

import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.user.request.GetAddressPopUpDataRequest;
import com.sankuai.sailortrade.address.client.user.response.GetAddressPopUpDataResponse;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.service.UserAddressService;
import com.sankuai.sailortrade.address.server.thrift.impl.UserAddressThriftServiceImpl;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

//@RunWith(MockitoJUnitRunner.class)
public class UserAddressRpcServiceTest {

    @Mock
    private UserAddressService userAddressService;
    @Mock
    private ConfigClient configClient;

    @InjectMocks
    private UserAddressThriftServiceImpl userAddressThriftService;

    //@Test
    public void testGetAddressPopUpData2() throws Exception {

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(123456L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        commonParam.setAppVersion("2.0.0");
        ApiContextHelper.setCommonParam(commonParam);

        GetAddressPopUpDataRequest request = new GetAddressPopUpDataRequest();
        request.setScene(1);
        request.setUserLongitude("116487500");
        request.setUserLatitude("40008200");

        Mockito.when(configClient.getExpPopUpV2AppVersion()).thenReturn("1.0.0");
        Mockito.when(configClient.isExpPopUpV2Switch()).thenReturn(true);
        Mockito.when(configClient.getExpPopUpV2SceneKey()).thenReturn("sceneKey");
        Mockito.when(configClient.getExpPopUpV2GroupKey()).thenReturn("groupKey");
        Mockito.when(configClient.getExpParamKey()).thenReturn("style");

        HashMap<String, String> params = new HashMap<>();
        params.put("style", "1");

        GetAddressPopUpDataResponse expectedResponse = new GetAddressPopUpDataResponse();
        when(userAddressService.getAddressPopUpData2(any(), any(), any(), any(), any(), anyBoolean(), anyInt())).thenReturn(expectedResponse);

        BaseResponse<GetAddressPopUpDataResponse> response = userAddressThriftService.getAddressPopUpData2(request);

        assertNotNull(response);
        assertNotNull(response.getData());
    }
}
