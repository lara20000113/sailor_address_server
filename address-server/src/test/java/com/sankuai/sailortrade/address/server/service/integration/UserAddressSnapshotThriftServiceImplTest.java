package com.sankuai.sailortrade.address.server.service.integration;

import com.github.database.rider.core.api.dataset.DataSet;
import com.github.database.rider.spring.api.DBRider;
import com.sankuai.sailor.delivery.mock.base.SailorMocker;
import com.sankuai.sailor.delivery.mock.configuration.MockBeanDefinitionRegistryPostProcessor;
import com.sankuai.sailor.delivery.mock.configuration.SailorMockAutoConfiguration;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.user.request.snapshot.BatchQuerySnapshotRequest;
import com.sankuai.sailortrade.address.client.user.request.snapshot.QuerySnapshotRequest;
import com.sankuai.sailortrade.address.client.user.response.snapshot.UserAddressSnapshotDto;
import com.sankuai.sailortrade.address.server.BaseTest;
import com.sankuai.sailortrade.address.server.configuration.SquirrelConfiguration;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.thrift.impl.UserAddressSnapshotThriftServiceImpl;
import org.apache.thrift.TException;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SailorMocker
@DBRider(dataSourceBeanName = "h2TestDataSource")
@Import({SailorMockAutoConfiguration.class, MockBeanDefinitionRegistryPostProcessor.class})
@ImportAutoConfiguration(exclude = {SquirrelConfiguration.class})
public class UserAddressSnapshotThriftServiceImplTest extends BaseTest {

    private static final String filePath = "integration/useraddresssnapshot/";

    @Autowired
    private UserAddressSnapshotThriftServiceImpl userAddressSnapshotThriftService;

    @Autowired
    private ConfigClient configClient;

    @Test
    @SailorMocker(filePath + "/mock.json")
    public void testQueryUserAddressSnapshotInvalidParam() throws TException {
        QuerySnapshotRequest request = new QuerySnapshotRequest();
        BaseResponse<UserAddressSnapshotDto> response = userAddressSnapshotThriftService.getUserAddressSnapshot(request);
        UserAddressSnapshotDto snapshotDto = response.getData();
        Assert.assertNull(snapshotDto);
    }

    @Test
    @SailorMocker(filePath + "/mock.json")
    public void testQueryUserAddressSnapshotWhenNotInDB() throws TException {
        QuerySnapshotRequest request = new QuerySnapshotRequest();
        request.setAddressSnapshotCode("1");
        request.setScene("test");
        BaseResponse<UserAddressSnapshotDto> response = userAddressSnapshotThriftService.getUserAddressSnapshot(request);
        UserAddressSnapshotDto snapshotDto = response.getData();
        Assert.assertNull(snapshotDto);
    }

    @Test
    @SailorMocker(filePath + "/mock.json")
    @DataSet(value = filePath + "/user_address_snapshot.yml", cleanAfter = true)
    public void testQueryUserAddressSnapshotWhenInDB() throws TException {
        QuerySnapshotRequest request = new QuerySnapshotRequest();
        request.setAddressSnapshotCode("1");
        request.setScene("test");
        BaseResponse<UserAddressSnapshotDto> response = userAddressSnapshotThriftService.getUserAddressSnapshot(request);
        UserAddressSnapshotDto snapshotDto = response.getData();
        Assert.assertNotNull(snapshotDto);
        Assert.assertEquals("Wpy", snapshotDto.getName());
        Assert.assertEquals(10000000001084L, snapshotDto.getUserId().longValue());
        Assert.assertEquals("852", snapshotDto.getInterCode());
        Assert.assertEquals("hongkong test", snapshotDto.getAddressName());
    }

    @Test
    @SailorMocker(filePath + "/mock.json")
    public void testBatchQueryUserAddressSnapshotInvalidParam() throws TException {
        BatchQuerySnapshotRequest batchQuerySnapshotRequest = new BatchQuerySnapshotRequest();
        BaseResponse<List<UserAddressSnapshotDto>> response = userAddressSnapshotThriftService.batchGetUserAddressSnapshot(batchQuerySnapshotRequest);
        List<UserAddressSnapshotDto> snapshotDtoList = response.getData();
        Assert.assertNull(response.getData());
    }

    @Test
    @SailorMocker(filePath + "/mock.json")
    public void testBatchQueryUserAddressSnapshotNotWhenInDB() throws TException {
        BatchQuerySnapshotRequest batchQuerySnapshotRequest = new BatchQuerySnapshotRequest();
        batchQuerySnapshotRequest.setScene("test");
        batchQuerySnapshotRequest.setAddressSnapshotCodes(Collections.singletonList("1"));
        BaseResponse<List<UserAddressSnapshotDto>> response = userAddressSnapshotThriftService.batchGetUserAddressSnapshot(batchQuerySnapshotRequest);
        List<UserAddressSnapshotDto> snapshotDtoList = response.getData();
        Assert.assertEquals(0, snapshotDtoList.size());
    }

    @Test
    @SailorMocker(filePath + "/mock.json")
    public void testBatchQueryUserAddressSnapshotTooManyCodes() throws TException {
        BatchQuerySnapshotRequest batchQuerySnapshotRequest = new BatchQuerySnapshotRequest();
        batchQuerySnapshotRequest.setScene("test");
        List<String> addressSnapshotCodes = new ArrayList<>();
        for(int i=0; i< configClient.getBatchSnapshotQuerySize() + 1; i++ ){
            addressSnapshotCodes.add(String.valueOf(i));
        }
        batchQuerySnapshotRequest.setAddressSnapshotCodes(addressSnapshotCodes);
        BaseResponse<List<UserAddressSnapshotDto>> response = userAddressSnapshotThriftService.batchGetUserAddressSnapshot(batchQuerySnapshotRequest);
        Assert.assertNull(response.getData());
    }

    @Test
    @SailorMocker(filePath + "/mock.json")
    @DataSet(value = filePath + "/user_address_snapshot.yml", cleanAfter = true)
    public void testBatchQueryUserAddressSnapshotWhenInDB() throws TException {
        BatchQuerySnapshotRequest batchQuerySnapshotRequest = new BatchQuerySnapshotRequest();
        batchQuerySnapshotRequest.setScene("test");
        batchQuerySnapshotRequest.setAddressSnapshotCodes(Collections.singletonList("1"));
        BaseResponse<List<UserAddressSnapshotDto>> response = userAddressSnapshotThriftService.batchGetUserAddressSnapshot(batchQuerySnapshotRequest);
        UserAddressSnapshotDto snapshotDto = response.getData().get(0);
        Assert.assertNotNull(snapshotDto);
        Assert.assertEquals("Wpy", snapshotDto.getName());
        Assert.assertEquals(10000000001084L, snapshotDto.getUserId().longValue());
        Assert.assertEquals("852", snapshotDto.getInterCode());
        Assert.assertEquals("hongkong test", snapshotDto.getAddressName());
    }
}

