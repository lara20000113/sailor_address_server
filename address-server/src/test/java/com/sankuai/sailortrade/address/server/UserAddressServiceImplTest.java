package com.sankuai.sailortrade.address.server;


import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressServiceImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserAddressServiceImplTest {

    @InjectMocks
    private UserAddressServiceImpl userAddressService;

    @Test
    public void testGetCityIdNormal() throws Throwable {
        UserAddress userAddress = new UserAddress();
        userAddress.setAdminList("[{\"level\":2,\"name\":\"1001\"}]");

        Integer cityId = (Integer) ReflectionTestUtils.invokeMethod(userAddressService, "getCityId", userAddress);

        assertEquals(Integer.valueOf(1001), cityId);
    }

    /**
     * 测试异常情况1，不包含level为2的AddressAdmin对象
     */
    @Test
    public void testGetCityIdException1() throws Throwable {
        UserAddress userAddress = new UserAddress();
        userAddress.setAdminList("[{\"level\":1,\"name\":\"1001\"}]");

        Integer cityId = (Integer) ReflectionTestUtils.invokeMethod(userAddressService, "getCityId", userAddress);

        assertNull(cityId);
    }
}
