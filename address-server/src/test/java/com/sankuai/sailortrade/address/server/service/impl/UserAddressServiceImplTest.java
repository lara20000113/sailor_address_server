package com.sankuai.sailortrade.address.server.service.impl;

import com.sankuai.sailortrade.address.client.user.dto.AddressPopUpChoice;
import com.sankuai.sailortrade.address.client.user.response.GetAddressPopUpDataResponse;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.configuration.I18nClientService;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.enums.AddressStructTypeEnum;
import com.sankuai.sailortrade.address.server.enums.I18nEnum;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.util.UserAddressTestDataGenerator;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserAddressServiceImplTest {

    @InjectMocks
    private UserAddressServiceImpl userAddressService;

    @Mock
    private I18nClientService i18nClientService;
    @Mock
    private ConfigClient configClient;

    @Mock
    private UserAddressDao userAddressDao;

    @Test
    public void testGetAddressPopUpData2FirstLoginWithLocation() throws Throwable {
        when(i18nClientService.getI18nValue(I18nEnum.WELCOME_TITLE.getKey())).thenReturn("Welcome back!");
        when(i18nClientService.getI18nValue(I18nEnum.CONFIRM_NEARBY_RESTAURANT.getKey())).thenReturn("Please confirm your location to find nearby restaurants");
        when(i18nClientService.getI18nValue(I18nEnum.USE_CURRENT_POI.getKey())).thenReturn("Use current location");
        Integer scene = 1;
        String userLatitude = "30.657";
        String userLongitude = "104.066";
        Boolean clientLastChoose = true;
        Boolean openLocation = true;
        String title = "Welcome back!";
        String subTitle = "Please confirm your location to find nearby restaurants";
        String choice = "Use current location";

        GetAddressPopUpDataResponse result = userAddressService.getAddressPopUpData2(scene, userLatitude, userLongitude, clientLastChoose, openLocation, false, 0);

        assertNotNull(result);
        assertEquals(title, result.getTitle());
        assertEquals(subTitle, result.getSubTitle());
        assertEquals(1, result.getChoices().size());
        assertEquals(new AddressPopUpChoice(1, choice), result.getChoices().get(0));
    }

    /*@Test
    public void testGetAddressPopUpData2NormalWithLocation() throws Throwable {
        // arrange
        Integer scene = 3;
        String userLatitude = "30.657";
        String userLongitude = "104.066";
        Boolean clientLastChoose = false;
        Boolean openLocation = true;
        String title = "Please confirm your location";
        String choice = "Use current location";
        when(i18nClientService.getI18nValue(I18nEnum.USE_CURRENT_POI.getKey())).thenReturn("Use current location");
        when(i18nClientService.getI18nValue(I18nEnum.CONFIRM_LOCATION.getKey())).thenReturn("Please confirm your location");


        // act
        GetAddressPopUpDataResponse result = userAddressService.getAddressPopUpData2(scene, userLatitude, userLongitude, clientLastChoose, openLocation, false);

        // assert
        assertNotNull(result);
        assertEquals(title, result.getTitle());
        assertEquals(1, result.getChoices().size());
        assertEquals(new AddressPopUpChoice(1, choice), result.getChoices().get(0));
    }*/

    /**
     * 测试getAddressPopUpData2方法，场景为点击地址，未开启定位
     */
    /*@Test
    public void testGetAddressPopUpData2ClickAddressWithoutLocation() throws Throwable {
        // arrange
        Integer scene = 4;
        String userLatitude = "30.657";
        String userLongitude = "104.066";
        Boolean clientLastChoose = false;
        Boolean openLocation = false;
        String title = "Please confirm your location";
        String choice = "Enable location for current position";
        when(i18nClientService.getI18nValue(I18nEnum.CONFIRM_LOCATION.getKey())).thenReturn("Please confirm your location");
        when(i18nClientService.getI18nValue(I18nEnum.ENABLE_CURRENT_POI.getKey())).thenReturn("Enable location for current position");


        // act
        GetAddressPopUpDataResponse result = userAddressService.getAddressPopUpData2(scene, userLatitude, userLongitude, clientLastChoose, openLocation, false);

        // assert
        assertNotNull(result);
        assertEquals(title, result.getTitle());
        assertEquals(1, result.getChoices().size());
        assertEquals(new AddressPopUpChoice(1, choice), result.getChoices().get(0));
    }*/

    /**
     * 测试getAddressPopUpData2方法，场景为超区，开启定位
     */
    /*@Test
    public void testGetAddressPopUpData2OutAreaWithLocation() throws Throwable {
        // arrange
        Integer scene = 5;
        String userLatitude = "30.657";
        String userLongitude = "104.066";
        Boolean clientLastChoose = false;
        Boolean openLocation = true;
        String title = "Please confirm your location";
        String choice = "Use current location";
        when(i18nClientService.getI18nValue(I18nEnum.USE_CURRENT_POI.getKey())).thenReturn("Use current location");
        when(i18nClientService.getI18nValue(I18nEnum.CONFIRM_LOCATION.getKey())).thenReturn("Please confirm your location");

        // act
        GetAddressPopUpDataResponse result = userAddressService.getAddressPopUpData2(scene, userLatitude, userLongitude, clientLastChoose, openLocation, false);

        // assert
        assertNotNull(result);
        assertEquals(title, result.getTitle());
        assertEquals(1, result.getChoices().size());
        assertEquals(new AddressPopUpChoice(1, choice), result.getChoices().get(0));
    }*/

    @Test
    public void testCheckPoiByStructType_WhenAddressStructDegradeIsTrue() throws Throwable {
        UserAddressBo userAddressBo = new UserAddressBo();
        when(configClient.isAddressStructDegrade()).thenReturn(true);
        boolean result = (boolean) ReflectionTestUtils.invokeMethod(userAddressService, "checkPoiByStructType", userAddressBo);
        assertTrue(result);
    }

    @Test
    public void testCheckPoiByStructType_WhenStructTypeIsSTRUCT_TYPE() throws Throwable {
        UserAddressBo userAddressBo = new UserAddressBo();
        userAddressBo.setStructType(AddressStructTypeEnum.STRUCT_TYPE.getCode());
        when(configClient.isAddressStructDegrade()).thenReturn(false);
        boolean result = (boolean) ReflectionTestUtils.invokeMethod(userAddressService, "checkPoiByStructType", userAddressBo);
        assertTrue(result);
    }

    @Test
    public void testCheckPoiByStructType_WhenStructTypeIsNotSTRUCT_TYPE() throws Throwable {
        UserAddressBo userAddressBo = new UserAddressBo();
        userAddressBo.setStructType((byte) (AddressStructTypeEnum.STRUCT_TYPE.getCode() + 1)); // 任意非STRUCT_TYPE的值
        when(configClient.isAddressStructDegrade()).thenReturn(false);
        boolean result = (boolean) ReflectionTestUtils.invokeMethod(userAddressService, "checkPoiByStructType", userAddressBo);
        assertFalse(result);
    }

    /**
     * 测试getAllAddressInUserV2方法，当userId为null时应返回空列表
     */
    @Test(expected = BizException.class)
    public void testGetAllAddressInUserV2_UserIdIsNull() throws Exception {
        // arrange
        Long userId = null;
        Integer scene = 1;
        Long shopId = 1L;
        String userLatitude = "30.543";
        String userLongitude = "104.076";
        Integer orderSource = 1;
        String bizLine = "KFOOD";
        Long poiId = 1L;
        Integer labelIconVersion = 0;

        // act
        List<UserAddressBo> result = userAddressService.getAllAddressInUserV2(userId, scene, shopId, userLatitude, userLongitude, orderSource, bizLine, poiId, labelIconVersion);
    }

    /**
     * 测试getAllAddressInUserV2方法，当scene不在有效范围内时应返回空列表
     */
    @Test(expected = BizException.class)
    public void testGetAllAddressInUserV2_SceneIsInvalid() throws Exception {
        // arrange
        Long userId = 1L;
        Integer scene = 999; // 无效的scene
        Long shopId = 1L;
        String userLatitude = "30.543";
        String userLongitude = "104.076";
        Integer orderSource = 1;
        String bizLine = "KFOOD";
        Long poiId = 1L;
        HashSet<Integer> validScenes = new HashSet<>(); // 假设有效的scene集合
        Integer labelIconVersion = 0;

        // act
        List<UserAddressBo> result = userAddressService.getAllAddressInUserV2(userId, scene, shopId, userLatitude, userLongitude, orderSource, bizLine, poiId, labelIconVersion);
    }

    /**
     * 测试getAllAddressInUserV2方法，当数据库中没有用户地址时应返回空列表
     */
    @Test
    public void testGetAllAddressInUserV2_NoUserAddressInDB() throws Exception {
        // arrange
        Long userId = 1L;
        Integer scene = 1;
        Long shopId = 1L;
        String userLatitude = "30.543";
        String userLongitude = "104.076";
        Integer orderSource = 1;
        String bizLine = "kfood";
        Long poiId = 1L;
        when(userAddressDao.getByUserId(anyLong())).thenReturn(Collections.emptyList());
        Integer labelIconVersion = 0;

        // act
        List<UserAddressBo> result = userAddressService.getAllAddressInUserV2(userId, scene, shopId, userLatitude, userLongitude, orderSource, bizLine, poiId, labelIconVersion);

        // assert
        assertTrue(result.isEmpty());
        verify(userAddressDao, times(1)).getByUserId(userId);
    }

    /**
     * 测试getAllAddressInUserV2方法，当bizLine为KFOOD且数据库中有用户地址时，应返回非空列表
     */
    //@Test
    public void testGetAllAddressInUserV2_WithUserAddressInDBAndBizLineKFOOD() throws Exception {
        // arrange
        Long userId = 1L;
        Integer scene = 1;
        Long shopId = 1L;
        String userLatitude = "30.543";
        String userLongitude = "104.076";
        Integer orderSource = 1;
        String bizLine = "KFOOD";
        Long poiId = 1L;
        Integer labelIconVersion = 0;

        List<UserAddressBo> testBoData = UserAddressTestDataGenerator.generateTestUserAddressBos();
        List<UserAddress> testData = UserAddressTestDataGenerator.generateTestUserAddresses();
        when(ApiContextHelper.getCommonParam().getRegion()).thenReturn("SA");
        when(ApiContextHelper.getCommonParam().getCityId()).thenReturn("1L");
        when(userAddressDao.getByUserId(anyLong())).thenReturn(testData);


        // act
        List<UserAddressBo> result = userAddressService.getAllAddressInUserV2(userId, scene, shopId, userLatitude, userLongitude, orderSource, bizLine, poiId, labelIconVersion);

        // assert
        assertFalse(result.isEmpty());
        verify(userAddressDao, times(1)).getByUserId(userId);
    }
}
