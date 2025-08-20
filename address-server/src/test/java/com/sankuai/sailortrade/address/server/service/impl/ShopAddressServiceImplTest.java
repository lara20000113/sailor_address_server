package com.sankuai.sailortrade.address.server.service.impl;

import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.shop.dao.ShopAddressDao;
import com.sankuai.sailortrade.address.server.shop.service.ShopAddressServiceImpl;
import com.sankuai.sailortrade.address.server.utils.GrayUtilHelper;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({GrayUtilHelper.class})
public class ShopAddressServiceImplTest {


    @InjectMocks
    private ShopAddressServiceImpl shopAddressService;

    @Mock
    private ShopAddressDao shopAddressDao;

    @Mock
    private ConfigClient configClient;

    @Mock
    private LbsRemoteService lbsRemoteService;

    @Test
    public void testGetShopAddressByPointGrayEnabledRemoteServiceAndDbReturnNonEmpty() {
        String polygon = "POLYGON ((114.142834 22.259753, 114.152189 22.273495, 114.177939 22.268014, 114.16927 22.250459, 114.142834 22.259753))";
        Integer cityId = 1;
        List<Long> remoteServiceResult = Arrays.asList(2L, 3L);
        List<Long> dbResult = Arrays.asList(2L, 3L);
        when(configClient.getSelectByPointGrayThreshold()).thenReturn(100);

        PowerMockito.mockStatic(GrayUtilHelper.class);
        PowerMockito.when(GrayUtilHelper.isGray(Mockito.anyInt())).thenReturn(true);
        when(lbsRemoteService.getShopIdByPolygon(anyString())).thenReturn(remoteServiceResult);
        when(shopAddressDao.getShopIdListByPoint(anyString(), anyInt())).thenReturn(dbResult);

        List<Long> result = shopAddressService.getShopAddressByPoint(polygon, cityId);

        Assert.assertNotNull(result);
        Assert.assertFalse(result.isEmpty());
        Assert.assertEquals(dbResult, result);
    }
}
