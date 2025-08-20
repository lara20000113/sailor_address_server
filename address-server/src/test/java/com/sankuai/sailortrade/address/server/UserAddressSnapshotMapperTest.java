package com.sankuai.sailortrade.address.server;

import com.github.database.rider.spring.api.DBRider;
import com.sankuai.sailor.delivery.mock.base.SailorMocker;
import com.sankuai.sailor.delivery.mock.configuration.MockBeanDefinitionRegistryPostProcessor;
import com.sankuai.sailor.delivery.mock.configuration.SailorMockAutoConfiguration;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressSnapshotMapper;
import com.sankuai.sailortrade.address.server.enums.AddressStructTypeEnum;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@SailorMocker
@DBRider(dataSourceBeanName = "h2TestDataSource")
@Import({SailorMockAutoConfiguration.class, MockBeanDefinitionRegistryPostProcessor.class})
public class UserAddressSnapshotMapperTest extends BaseTest  {

    @Resource
    private UserAddressSnapshotMapper userAddressSnapshotMapper;

    @Test
    public void testInsertAndSelect() {
        UserAddressSnapshot snapshot = buildUserAddressSnapshot(200001, "100");
        userAddressSnapshotMapper.insert(snapshot);

        UserAddressSnapshot result = userAddressSnapshotMapper.selectBySnapshotCode("100");
        Assert.assertNotNull(result);
    }

    @Test
    public void testBatchSelect() {
        UserAddressSnapshot snapshot1 = buildUserAddressSnapshot(200002, "101");
        UserAddressSnapshot snapshot2 = buildUserAddressSnapshot(200002, "102");
        userAddressSnapshotMapper.insert(snapshot1);
        userAddressSnapshotMapper.insert(snapshot2);

        List<UserAddressSnapshot> list = userAddressSnapshotMapper.selectBySnapshotCodes(Lists.newArrayList("101", "102", "103"));
        Assert.assertNotNull(list);
        Assert.assertEquals(2, list.size());
        Map<String, UserAddressSnapshot> map = list.stream()
                .collect(Collectors.toMap(UserAddressSnapshot::getAddressSnapshotCode, Function.identity()));
        UserAddressSnapshot snapshot = map.get("101");
        Assert.assertNotNull(snapshot);
        Assert.assertEquals(snapshot1.getAddressId(), snapshot.getAddressId());
        Assert.assertEquals(snapshot1.getUserId(), snapshot.getUserId());
        Assert.assertEquals(snapshot1.getName(), snapshot.getName());
        Assert.assertEquals(snapshot1.getGenderId(), snapshot.getGenderId());
        Assert.assertEquals(snapshot1.getLatitude(), snapshot.getLatitude());
        Assert.assertEquals(snapshot1.getLongitude(), snapshot.getLongitude());
    }

    private UserAddressSnapshot buildUserAddressSnapshot(long userId, String snapshotCode) {
        UserAddressSnapshot snapshot = new UserAddressSnapshot();
        snapshot.setAddressSnapshotCode(snapshotCode);
        snapshot.setAddressId(1L);
        snapshot.setUserId(userId);
        snapshot.setName("张三");
        snapshot.setGenderId((byte) 1);
        snapshot.setInterCode("86");
        snapshot.setPhoneEncrypt("13812345678sdfasdfsdf");
        snapshot.setAddressName("某某小区");
        snapshot.setHouseNumber("");
        snapshot.setUnitNumberEncrypt("2单元");
        snapshot.setBuildingNumberEncrypt("1期");
        snapshot.setAddressLocationEncrypt("某某城市");
        snapshot.setLatitude("39.123456");
        snapshot.setLongitude("116.123456");
        snapshot.setAddressSource(1);
        snapshot.setAdminList("某某区某某路");
        snapshot.setInternational("某某地区，某某语言，某某时区");
        snapshot.setExtra("{\"key\":\"value\"}");
        snapshot.setCtime(System.currentTimeMillis());
        snapshot.setUtime(System.currentTimeMillis());
        snapshot.setValid(true);
        snapshot.setUnitNumberEncrypt("加密后的单位号码/楼层");
        snapshot.setBuildingNumberEncrypt("加密后的期数/座数");
        snapshot.setPhoneEncrypt("加密后的收货人电话");
        snapshot.setStructType(AddressStructTypeEnum.NOT_STRUCT_TYPE.getCode());
        snapshot.setAddressDetail("详细地址信息");
        snapshot.setBizLine("kfood");
        snapshot.setCustomerType((byte) 1);
        snapshot.setDetailsV2Encrypt("gcc+mega 新增结构化地址信息");
        snapshot.setRegion("HK");
        return snapshot;
    }
}
