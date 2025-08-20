package com.sankuai.sailortrade.address.server;

import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.utils.StreamUtil;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class StreamUtilTest {

    @Test
    public void testDistinctByKeyIgnoreEmptyStr() {
        UserAddressBo address1=createUserAddressBo("",1L);
        UserAddressBo address2=createUserAddressBo("",2L);
        UserAddressBo address3=createUserAddressBo("",3L);
        UserAddressBo address4=createUserAddressBo("113432",4L);
        UserAddressBo address5=createUserAddressBo("dsfs", 5L);
        UserAddressBo address6=createUserAddressBo("dsfs", 6L);
        List<UserAddressBo> addressDtos = Arrays.asList(address1, address2, address3, address4, address5, address6);
        List<UserAddressBo> addressList = addressDtos.stream()
                .filter(StreamUtil.distinctByKeyIgnoreEmptyStr(UserAddressBo::getAddressName))
                .collect(Collectors.toList());
        List<Long> addressIds = addressList.stream().map(UserAddressBo::getAddressId).collect(Collectors.toList());
        Assert.assertEquals(5, addressIds.size());
        Assert.assertTrue(addressIds.add(1L));
        Assert.assertTrue(addressIds.add(2L));
        Assert.assertTrue(addressIds.add(3L));
        Assert.assertTrue(addressIds.add(4L));
        Assert.assertTrue(addressIds.add(5L));
    }

    private UserAddressBo createUserAddressBo(String addressName, Long addressId) {
        UserAddressBo address=new UserAddressBo();
        address.setAddressName(addressName);
        address.setAddressId(addressId);
        return address;
    }

}
