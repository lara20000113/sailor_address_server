package com.sankuai.sailortrade.address.server;

import com.sankuai.sailorscm.fence.query.client.thrift.param.InFenceBatchJudgeParam;
import com.sankuai.sailorscm.fence.query.client.thrift.param.InFenceJudgeParam;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.remote.ScmRemoteService;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ScmRemoteServiceTest {

    @InjectMocks
    private ScmRemoteService scmRemoteService;

    @Mock
    private ConfigClient configClient;

    @Mock
    private LbsRemoteService lbsRemoteService;

    @Test
    public void testSetCityRegionWhenGetI18nDegradeReturnTrue() throws Throwable {
        InFenceJudgeParam request = new InFenceJudgeParam();
        when(configClient.isI18nDegrade()).thenReturn(true);

        ReflectionTestUtils.invokeMethod(scmRemoteService, "setCityRegion", request, null, "region","39.916527", "116.397128");

        assertEquals(null, request.getCityId());
        assertEquals(null, request.getRegion());
    }

    @Test
    public void testSetInServiceBatchCityRegionWhenGetI18nDegradeReturnTrue() throws Throwable {
        InFenceBatchJudgeParam request = new InFenceBatchJudgeParam();
        when(configClient.isI18nDegrade()).thenReturn(true);

        ReflectionTestUtils.invokeMethod(scmRemoteService, "setInServiceBatchCityRegion", request, null, "region", "39.916527", "116.397128");

        assertEquals(null, request.getCityId());
        assertEquals(null, request.getRegion());
    }

    @Test
    public void testSetCityRegionWhenCityIdIsNotNull() throws Throwable {
        InFenceJudgeParam request = new InFenceJudgeParam();
        when(configClient.isI18nDegrade()).thenReturn(false);

        ReflectionTestUtils.invokeMethod(scmRemoteService, "setCityRegion", request, 1, "region", "39.916527", "116.397128");

        assertEquals(Integer.valueOf(1), request.getCityId());
        assertEquals("region", request.getRegion());
    }

    @Test
    public void testSetInServiceBatchCityRegionWhenCityIdIsNotNull() throws Throwable {
        InFenceBatchJudgeParam request = new InFenceBatchJudgeParam();
        when(configClient.isI18nDegrade()).thenReturn(false);

        ReflectionTestUtils.invokeMethod(scmRemoteService, "setInServiceBatchCityRegion", request, 1, "region", "39.916527", "116.397128");

        assertEquals(Integer.valueOf(1), request.getCityId());
        assertEquals("region", request.getRegion());
    }

    @Test
    public void testSetCityRegionWhenCityIdIsNull() throws Throwable {
        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);
        InFenceJudgeParam request = new InFenceJudgeParam();
        when(configClient.isI18nDegrade()).thenReturn(false);
        when(lbsRemoteService.queryCityInfo(anyString(),anyString())).thenReturn(null);
        when(configClient.isI18nLbsCityDegrade()).thenReturn(true);
        ReflectionTestUtils.invokeMethod(scmRemoteService, "setCityRegion", request, null, null, "39.916527", "116.397128");
        verify(lbsRemoteService,times(1)).queryCityInfo(anyString(),anyString());
    }

    @Test
    public void testSetInServiceBatchCityRegionWhenCityIdIsNull() throws Throwable {
        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);
        InFenceBatchJudgeParam request = new InFenceBatchJudgeParam();
        when(configClient.isI18nDegrade()).thenReturn(false);
        when(lbsRemoteService.queryCityInfo(anyString(),anyString())).thenReturn(null);
        when(configClient.isI18nLbsCityDegrade()).thenReturn(true);

        ReflectionTestUtils.invokeMethod(scmRemoteService, "setInServiceBatchCityRegion", request, null, null, "39.916527", "116.397128");
        verify(lbsRemoteService,times(1)).queryCityInfo(anyString(),anyString());
    }
}
