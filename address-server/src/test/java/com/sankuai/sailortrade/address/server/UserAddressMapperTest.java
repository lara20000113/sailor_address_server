package com.sankuai.sailortrade.address.server;

import com.github.database.rider.spring.api.DBRider;
import com.sankuai.sailor.delivery.mock.base.SailorMocker;
import com.sankuai.sailor.delivery.mock.configuration.MockBeanDefinitionRegistryPostProcessor;
import com.sankuai.sailor.delivery.mock.configuration.SailorMockAutoConfiguration;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressExample;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
import com.sankuai.sailortrade.address.server.enums.AddressStructTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.annotation.MapperScans;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@SailorMocker
@DBRider(dataSourceBeanName = "h2TestDataSource")
@Import({SailorMockAutoConfiguration.class, MockBeanDefinitionRegistryPostProcessor.class})
public class UserAddressMapperTest extends BaseTest {

    @Resource
    private UserAddressMapper userAddressMapper;

    @Test
    public void testInsertSelectiveAndSelectByExample() {
        UserAddress userAddress = mockUserAddress(1001L);
        userAddressMapper.insertSelective(userAddress);

        UserAddressExample example = new UserAddressExample();
        example.createCriteria()
                .andUserIdEqualTo(1001L)
                .andValidEqualTo(true);
        List<UserAddress> userAddresseList = userAddressMapper.selectByExample(example);
        Assert.assertEquals(1, userAddresseList.size());
        UserAddress userAddressDB = userAddresseList.get(0);
        Assert.assertEquals(userAddress.getAddressName(), userAddressDB.getAddressName());
    }

    @Test
    public void testUpdateByExampleSelectiveAndSelectByPrimaryKey() {
        UserAddress userAddress = mockUserAddress(1002L);
        userAddressMapper.insertSelective(userAddress);

        UserAddressExample example = new UserAddressExample();
        example.createCriteria()
                .andUserIdEqualTo(1002L)
                .andValidEqualTo(true);

        userAddress.setAddressDetail("TEST ADDRESS");
        userAddress.setStructType((byte) 1);
        userAddressMapper.updateByExampleSelective(userAddress, example);

        UserAddress userAddress1 = userAddressMapper.selectByPrimaryKey(userAddress.getId());
        Assert.assertEquals("TEST ADDRESS", userAddress1.getAddressDetail());
        Assert.assertEquals(AddressStructTypeEnum.NOT_STRUCT_TYPE.getCode(), userAddress1.getStructType().byteValue());
    }


    private UserAddress mockUserAddress(long userId) {
        UserAddress userAddress = new UserAddress();
        userAddress.setUserId(userId);
        userAddress.setName("张三");
        userAddress.setGenderId((byte) 1);
        userAddress.setInterCode("+86");
        userAddress.setPhone("13812345678");
        userAddress.setAddressName("某某小区");
        userAddress.setHouseNumber("123号");
        userAddress.setUnitNumber("2单元");
        userAddress.setBuildingNumber("1期");
        userAddress.setAddressLocation("某某城市");
        userAddress.setLatitude("39.123456");
        userAddress.setLongitude("116.123456");
        userAddress.setAddressSource(1);
        userAddress.setAdminList("某某区某某路");
        userAddress.setInternational("某某地区，某某语言，某某时区");
        userAddress.setExtra("{\"key\":\"value\"}");
        userAddress.setLastUseTime(System.currentTimeMillis());
        userAddress.setCtime(System.currentTimeMillis());
        userAddress.setUtime(System.currentTimeMillis());
        userAddress.setValid(true);
        userAddress.setUnitNumberEncrypt("加密后的单位号码/楼层");
        userAddress.setBuildingNumberEncrypt("加密后的期数/座数");
        userAddress.setPhoneToken("收货人电话Token");
        userAddress.setPhoneEncrypt("加密后的收货人电话");
        userAddress.setStructType(AddressStructTypeEnum.NOT_STRUCT_TYPE.getCode());
        userAddress.setAddressDetail("详细地址信息");
        return userAddress;
    }
}
