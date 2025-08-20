package com.sankuai.sailortrade.address.server.service.impl.remote;

import com.sankuai.sailor.delivery.lbs.thrift.SailorLbsUserThriftService;
import com.sankuai.sailor.delivery.lbs.thrift.exception.SailorLbsException;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsAddressSearchPois;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsAddressSearchResponse;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ApiContextHelper.class})
@SpringBootTest
public class LbsRemoteServiceTest {

    @InjectMocks
    private LbsRemoteService lbsRemoteService;

    @Mock
    private SailorLbsUserThriftService sailorLbsUserThriftService;

    @Mock
    private ConfigClient configClient;

    @Test
    public void testGetPoi() throws SailorLbsException {
        when(configClient.isDegradeForMeituanPoi()).thenReturn(false);
        SailorCLbsAddressSearchResponse response = new SailorCLbsAddressSearchResponse();
        List<SailorCLbsAddressSearchPois> pois = Lists.newArrayList();
        SailorCLbsAddressSearchPois poi = new SailorCLbsAddressSearchPois();
        pois.add(poi);
        response.setPois(pois);
        when(sailorLbsUserThriftService.queryNearbyAddress(any())).thenReturn(response);
        PowerMockito.mockStatic(ApiContextHelper.class);
        PowerMockito.when(ApiContextHelper.getCommonParam()).thenReturn(new ApiCommonParam());
        SailorCLbsAddressSearchPois result = lbsRemoteService.getPoiInfo("22.291626", "114.121733");
        Assert.assertNotNull(result);
    }
}
