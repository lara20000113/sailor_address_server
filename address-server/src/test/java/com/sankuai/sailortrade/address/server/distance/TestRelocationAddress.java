package com.sankuai.sailortrade.address.server.distance;

import com.sankuai.sailortrade.address.client.user.request.RelocationAddressRequest;
import com.sankuai.sailortrade.address.client.user.response.RelocationAddressResponse;
import com.sankuai.sailortrade.address.server.service.UserAddressService;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import org.apache.thrift.TException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.powermock.api.mockito.PowerMockito;

// Ensure PowerMockRunner is used
@ExtendWith(MockitoExtension.class)
public class TestRelocationAddress {

    @InjectMocks
    private UserAddressService userAddressService;

   // @Test
    public void testRelocationAddress() throws TException {
        RelocationAddressRequest request = new RelocationAddressRequest();
        request.setBusinessCode(1);
        request.setAb(2);
        request.setAddressId(123L);
        request.setUserLatitude("40.0229");
        request.setUserLongitude("126.472021");
        request.setAddressLatitude("40.0256");
        request.setAddressLongitude("126.472021");

        RelocationAddressResponse response = userAddressService.compareLbsAndRelocateBestAddr(request);
        Assert.assertNotNull(response);
        Assert.assertTrue(response.getIsSameAddress());
    }
}
