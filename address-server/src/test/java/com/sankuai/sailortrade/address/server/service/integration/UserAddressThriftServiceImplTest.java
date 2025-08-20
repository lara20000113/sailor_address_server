package com.sankuai.sailortrade.address.server.service.integration;

import cn.hutool.core.lang.Assert;
import com.github.database.rider.spring.api.DBRider;
import com.sankuai.osgexhibition.product.consumer.portal.model.common.BaseResponseDTO;
import com.sankuai.osgexhibition.product.consumer.portal.tservice.address.AddressTService;
import com.sankuai.osgexhibition.product.consumer.portal.tservice.address.QueryUserAddressTResponse;
import com.sankuai.osgexhibition.product.consumer.portal.tservice.address.UserAddressInfo;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsAddressSearchPois;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsSearchFirstAddressView;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCommonResponse;
import com.sankuai.sailor.delivery.mock.base.SailorMocker;
import com.sankuai.sailor.delivery.mock.configuration.MockBeanDefinitionRegistryPostProcessor;
import com.sankuai.sailor.delivery.mock.configuration.SailorMockAutoConfiguration;
import com.sankuai.sailor.delivery.mock.utils.JSONParamReader;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.client.user.dto.NamePhoneItem;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import com.sankuai.sailortrade.address.client.user.request.*;
import com.sankuai.sailortrade.address.client.user.response.GetAddressPopUpDataResponse;
import com.sankuai.sailortrade.address.client.user.response.GetAllAddressInUserResponse;
import com.sankuai.sailortrade.address.client.user.response.GetUserAddressResponse;
import com.sankuai.sailortrade.address.client.user.response.SaveOrUpdateUserAddressResponse;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSchema;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressSchemaMapper;
import com.sankuai.sailortrade.address.server.BaseTest;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.converter.UserAddressConverter;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.dao.UserAddressSnapshotDao;
import com.sankuai.sailortrade.address.server.enums.AddressStructTypeEnum;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.service.UserAddressService;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressServiceImpl;
import com.sankuai.sailortrade.address.server.service.strategy.impl.GccMegaUserAddressHandler;
import com.sankuai.sailortrade.address.server.service.strategy.impl.KeemartAddressBizLineHandler;
import com.sankuai.sailortrade.address.server.thrift.impl.UserAddressThriftServiceImpl;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import org.apache.commons.collections.CollectionUtils;
import org.apache.thrift.TException;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.assertNotNull;

@SailorMocker
@DBRider(dataSourceBeanName = "h2TestDataSource")
@Import({SailorMockAutoConfiguration.class, MockBeanDefinitionRegistryPostProcessor.class})
public class UserAddressThriftServiceImplTest extends BaseTest {

    @Autowired
    private UserAddressThriftServiceImpl userAddressThriftService;

    private static final String PATH = "integration/";

    @Resource
    private UserAddressMapper userAddressMapper;

    @Resource
    private UserAddressDao userAddressDao;

    @Autowired
    private UserAddressService userAddressService;

    @Autowired
    private UserAddressSnapshotDao userAddressSnapshotDao;

    @Autowired
    private ConfigClient configClient;

    @Autowired
    private ApplicationContext applicationContext;

    @Resource
    private UserAddressSchemaMapper userAddressSchemaMapper;


    @SailorMocker(PATH + "saveaddress/mock.json")
    @Test
    public void testSaveAddress() throws TException {
        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(123456L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);
        SaveOrUpdateUserAddressRequest request = JSONParamReader.readFromFile(PATH+"saveaddress/request.json", SaveOrUpdateUserAddressRequest.class);
        BaseResponse<SaveOrUpdateUserAddressResponse> response = userAddressThriftService.saveOrUpdateUserAddress(request);
        Assert.notNull(response);
        Assert.isTrue(response.getCode()==0);


        List<UserAddress> userAddresses = userAddressDao.getByUserId(123456L);
        Assert.isTrue(CollectionUtils.isNotEmpty(userAddresses));
        UserAddress userAddress = userAddresses.get(0);
        Assert.isTrue(Objects.equals(userAddress.getAddressName(), "香港"));
        Assert.isTrue(Objects.equals(userAddress.getAddressSource(), 2));
        Assert.isTrue(Objects.equals(userAddress.getLatitude(), "22.3193039"));
        Assert.isTrue(Objects.equals(userAddress.getLongitude(), "114.1693611"));
        Assert.isTrue(Objects.equals(userAddress.getPhone(), "123456789"));
    }

    @Test
    public void testSaveAddressV2() throws TException, GeneralSecurityException {
        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(123456L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);
        SaveOrUpdateUserAddressRequest request = JSONParamReader.readFromFile(PATH+"saveaddress/request_saveOrUpdateUserAddressV2.json", SaveOrUpdateUserAddressRequest.class);
        BaseResponse<SaveOrUpdateUserAddressResponse> response = userAddressThriftService.saveOrUpdateUserAddressV2(request);
        Assert.notNull(response);
        Assert.isTrue(response.getCode()==0);


        List<UserAddress> userAddresses = userAddressDao.getByUserId(123456L);
        Assert.isTrue(CollectionUtils.isNotEmpty(userAddresses));
        UserAddress userAddress = userAddresses.get(0);
        Assert.isTrue(Objects.equals(userAddress.getAddressName(), "香港"));
        Assert.isTrue(Objects.equals(userAddress.getAddressSource(), 2));
        Assert.isTrue(Objects.equals(userAddress.getLatitude(), "22.3193039"));
        Assert.isTrue(Objects.equals(userAddress.getLongitude(), "114.1693611"));
        Assert.isTrue(Objects.equals(userAddress.getPhone(), "123456789"));
    }

    @Test
    public void saveOrUpdateUserAddressWithSnapshot() throws TException {
        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(666L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);

        SaveUserAddressBo saveUserAddressBo = new SaveUserAddressBo();

        SaveOrUpdateUserAddressRequest request = JSONParamReader.readFromFile(PATH+"saveaddress/request.json", SaveOrUpdateUserAddressRequest.class);
        UserAddressBo userAddressBo = UserAddressConverter.INSTANCE.dto2Bo(request.getUserAddress());
        saveUserAddressBo.setSaveOrUpdateUserAddressRequest(request);
        saveUserAddressBo.setUserAddressBo(userAddressBo);

        SaveOrUpdateUserAddressResponse response = userAddressService.saveOrUpdateUserAddressWithSnapshot(saveUserAddressBo);
        Assert.notNull(response);

        List<UserAddress> userAddresses = userAddressDao.getByUserId(666L);
        Assert.isTrue(CollectionUtils.isNotEmpty(userAddresses));
        UserAddress userAddress = userAddresses.get(0);
        Assert.isTrue(Objects.equals(userAddress.getAddressName(), "香港"));
        Assert.isTrue(Objects.equals(userAddress.getAddressSource(), 2));
        Assert.isTrue(Objects.equals(userAddress.getLatitude(), "22.3193039"));
        Assert.isTrue(Objects.equals(userAddress.getLongitude(), "114.1693611"));

        UserAddressSnapshot snapshot = userAddressSnapshotDao.selectBySnapshotCode(userAddress.getAddressSnapshotCode());
        Assert.isTrue(Objects.equals(snapshot.getAddressName(), userAddress.getAddressName()));
        Assert.isTrue(Objects.equals(snapshot.getLatitude(), userAddress.getLatitude()));
        Assert.isTrue(Objects.equals(snapshot.getLongitude(), userAddress.getLongitude()));
        Assert.isTrue(Objects.equals(snapshot.getUserId(), userAddress.getUserId()));
        Assert.isTrue(Objects.equals(snapshot.getAddressId(), userAddress.getId()));


    }

    @Test
    public void saveOrUpdateUserAddressWithSnapshotV2() throws TException, GeneralSecurityException {
        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(666L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);


        SaveOrUpdateUserAddressRequest request = JSONParamReader.readFromFile(PATH+"saveaddress/request_saveOrUpdateUserAddressV2.json", SaveOrUpdateUserAddressRequest.class);
        SaveOrUpdateUserAddressResponse response = userAddressService.saveOrUpdateUserAddressWithSnapshotV2(request);
        Assert.notNull(response);

        List<UserAddress> userAddresses = userAddressDao.getByUserId(666L);
        Assert.isTrue(CollectionUtils.isNotEmpty(userAddresses));
        UserAddress userAddress = userAddresses.get(0);
        Assert.isTrue(Objects.equals(userAddress.getAddressName(), "香港"));
        Assert.isTrue(Objects.equals(userAddress.getAddressSource(), 2));
        Assert.isTrue(Objects.equals(userAddress.getLatitude(), "22.3193039"));
        Assert.isTrue(Objects.equals(userAddress.getLongitude(), "114.1693611"));

        UserAddressSnapshot snapshot = userAddressSnapshotDao.selectBySnapshotCode(userAddress.getAddressSnapshotCode());
        Assert.isTrue(Objects.equals(snapshot.getAddressName(), userAddress.getAddressName()));
        Assert.isTrue(Objects.equals(snapshot.getLatitude(), userAddress.getLatitude()));
        Assert.isTrue(Objects.equals(snapshot.getLongitude(), userAddress.getLongitude()));
        Assert.isTrue(Objects.equals(snapshot.getUserId(), userAddress.getUserId()));
        Assert.isTrue(Objects.equals(snapshot.getAddressId(), userAddress.getId()));


    }

    @Test
    public void saveOrUpdateUserAddressWithSnapshotV2GccMega() throws TException, GeneralSecurityException {
        insertMockSchema_BR();

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(777L);
        commonParam.setCityId("102306232");
        commonParam.setRegion("BR");
        commonParam.setAppVersion("3.0.0");
        ApiContextHelper.setCommonParam(commonParam);


        SaveOrUpdateUserAddressRequest request = JSONParamReader.readFromFile(PATH+"saveaddress/request_saveOrUpdateUserAddressV2GccMega.json", SaveOrUpdateUserAddressRequest.class);
        SaveOrUpdateUserAddressResponse response = userAddressService.saveOrUpdateUserAddressWithSnapshotV2(request);
        Assert.notNull(response);

        List<UserAddress> userAddresses = userAddressDao.getByUserId(777L);
        Assert.isTrue(CollectionUtils.isNotEmpty(userAddresses));
        UserAddress userAddress = userAddresses.get(0);
        Assert.isTrue(Objects.equals(userAddress.getAddressName(), "巴西"));
        Assert.isTrue(Objects.equals(userAddress.getAddressSource(), 1));
        Assert.isTrue(Objects.equals(userAddress.getLatitude(), "-15.7983393"));
        Assert.isTrue(Objects.equals(userAddress.getLongitude(), "-47.8755411"));

        UserAddressSnapshot snapshot = userAddressSnapshotDao.selectBySnapshotCode(userAddress.getAddressSnapshotCode());
        Assert.isTrue(Objects.equals(snapshot.getAddressName(), userAddress.getAddressName()));
        Assert.isTrue(Objects.equals(snapshot.getLatitude(), userAddress.getLatitude()));
        Assert.isTrue(Objects.equals(snapshot.getLongitude(), userAddress.getLongitude()));
        Assert.isTrue(Objects.equals(snapshot.getUserId(), userAddress.getUserId()));
        Assert.isTrue(Objects.equals(snapshot.getAddressId(), userAddress.getId()));


    }

    @Test
    public void saveOrUpdateUserAddressWithSnapshotV2GccMega_InValidInputFields() throws TException, GeneralSecurityException {
        insertMockSchema_BR();

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(888L);
        commonParam.setCityId("102306232");
        commonParam.setRegion("BR");
        commonParam.setAppVersion("3.0.0");
        ApiContextHelper.setCommonParam(commonParam);


        SaveOrUpdateUserAddressRequest request = JSONParamReader.readFromFile(PATH+"saveaddress/request_saveOrUpdateUserAddressV2GccMega.json", SaveOrUpdateUserAddressRequest.class);
        UserAddressDto userAddressDto = request.getUserAddress();
        userAddressDto.setExtra("{\"paramsSkipList\": [],\"scenes\":1,\"locale\":\"en\",\"mapPoiId\":\"ChIJy5qIVN2Fzz8Rn_lForEMwv4\",\"mapSource\":\"google\",\"mapPoiType\":1,\"remark\":\"\",\"addressStruct\":{\"id\":\"ChIJy5qIVN2Fzz8Rn_lForEMwv4\",\"city\":\"Al Kuwayt\",\"name\":\"9XGJ+QRF, Al Haka St, Al Kuwayt, Kuwait\",\"source\":\"google\",\"street\":\"Al Haka Street\",\"address\":\"9XGJ+QRF, Al Haka St, Al Kuwayt, Kuwait\",\"country\":\"Kuwait\",\"premise\":\"\",\"distance\":\"64\",\"district\":\"Sharq\",\"plusCode\":\"9XGJ+QRF\",\"province\":\"Al Asimah Governate\",\"viewport\":\"{\\\"southwest\\\":\\\"47.9807099197085,29.3755909197085\\\",\\\"northeast\\\":\\\"47.9834078802915,29.3782888802915\\\"}\",\"postalCode\":\"\",\"subPremise\":\"\",\"subDistrict\":\"\",\"neighborhood\":\"\",\"streetNumber\":\"\",\"countryShortName\":\"KW\",\"provinceShortName\":\"Al Asimah Governate\"},\"deliveryType\":0,\"deliveryLocationType\":0}");
        try {
            userAddressService.saveOrUpdateUserAddressWithSnapshotV2(request);
            // 如果没有抛出异常，测试失败
            Assert.isTrue(false, "Expected BizException but no exception was thrown");
        } catch (BizException e) {
            // 验证异常类型和错误码
            Assert.isTrue(e.getCode() == TRespCodeEnum.PARAM_ERROR,
                    "Expected error code " + TRespCodeEnum.PARAM_ERROR.getCode() + " but got " + e.getCode());
            List<UserAddress> userAddresses = userAddressDao.getByUserId(888L);
            Assert.isTrue(userAddresses == null || userAddresses.isEmpty(),
                    "No address should be saved when validation fails");
        }

    }

    @Test
    public void saveOrUpdateUserAddressWithSnapshotV2GccMega_PoiCheckThrowBizException() throws TException, GeneralSecurityException, NoSuchFieldException, IllegalAccessException {
        insertMockSchema_BR();

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(999L);
        commonParam.setCityId("102306232");
        commonParam.setRegion("BR");
        commonParam.setAppVersion("3.0.0");
        ApiContextHelper.setCommonParam(commonParam);

        GccMegaUserAddressHandler handler = applicationContext.getBean(GccMegaUserAddressHandler.class);

        Field lbsField = GccMegaUserAddressHandler.class.getDeclaredField("lbsRemoteService");
        lbsField.setAccessible(true);
        // 保存原始的 lbsRemoteService
        LbsRemoteService originalLbsRemoteService = (LbsRemoteService) lbsField.get(handler);
        LbsRemoteService mockLbsRemoteService = Mockito.mock(LbsRemoteService.class);

        Field userAddressField = GccMegaUserAddressHandler.class.getDeclaredField("userAddressService");
        userAddressField.setAccessible(true);
        // 保存原始的 userAddressService
        UserAddressServiceImpl originalUserAddressService = (UserAddressServiceImpl) userAddressField.get(handler);
        UserAddressServiceImpl mockUserAddressService = Mockito.mock(UserAddressServiceImpl.class);

        try {
            // 创建 mock 的返回值
            SailorCLbsAddressSearchPois pois = new SailorCLbsAddressSearchPois();
            pois.setId("ChIJFaMK2shZzpQRanfJ8jGUn9U");
            pois.setName("Av. Paulista");
            pois.setAddress("Av. Paulista, São Paulo - SP, Brazil");
            pois.setDistance("2655");
            pois.setLocation("-46.6564943,-23.5613545");
            pois.setSource("google");
            SailorCLbsSearchFirstAddressView addressView = new SailorCLbsSearchFirstAddressView();
            addressView.setPoi(pois);
            addressView.setDirectDistance(655);
            SailorCommonResponse<SailorCLbsSearchFirstAddressView> mockResponse = new SailorCommonResponse<SailorCLbsSearchFirstAddressView>();
            mockResponse.setCode(0);
            mockResponse.setMsg("success");
            mockResponse.setData(addressView);

            // 设置 mock 行为
            Mockito.when(mockLbsRemoteService.verifyAddressGccMega(Mockito.any(), Mockito.any())).thenReturn(mockResponse);
            BizException bizException = new BizException(TRespCodeEnum.ADDRESS_CHECK_DISTANCE,
                    I18nClientHolder.basicClient.getText(TRespCodeEnum.ADDRESS_CHECK_DISTANCE.getMsgI18nKey()));
            Mockito.doThrow(bizException).when(mockUserAddressService).throwIfValidPoiExists(Mockito.any(), Mockito.any(), Mockito.any());

            // 注入 mock 对象
            lbsField.set(handler, mockLbsRemoteService);
            userAddressField.set(handler, mockUserAddressService);

            SaveOrUpdateUserAddressRequest request = JSONParamReader.readFromFile(PATH+"saveaddress/request_saveOrUpdateUserAddressV2GccMega.json", SaveOrUpdateUserAddressRequest.class);
            try {
                userAddressService.saveOrUpdateUserAddressWithSnapshotV2(request);
                // 如果没有抛出异常，测试失败
                Assert.isTrue(false, "Expected BizException but no exception was thrown");
            } catch (BizException e) {
                // 验证异常类型和错误码
                Assert.isTrue(e.getCode() == TRespCodeEnum.ADDRESS_CHECK_DISTANCE,
                        "Expected error code " + TRespCodeEnum.ADDRESS_CHECK_DISTANCE.getCode() + " but got " + e.getCode());
                List<UserAddress> userAddresses = userAddressDao.getByUserId(999L);
                Assert.isTrue(userAddresses == null || userAddresses.isEmpty(),
                        "No address should be saved when validation fails");

                // 验证 mock 方法被调用
                Mockito.verify(mockLbsRemoteService).verifyAddressGccMega(Mockito.any(), Mockito.any());
                Mockito.verify(mockUserAddressService).throwIfValidPoiExists(Mockito.any(), Mockito.any(), Mockito.any());
            }
        } finally {
            // 恢复原始对象
            lbsField.set(handler, originalLbsRemoteService);
            userAddressField.set(handler, originalUserAddressService);
        }
    }

   @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
//    @DataSet(value = {PATH+"getalladdressinuser/user_address.yml"}, cleanAfter = true)
    public void testGetAllAddressInUser$Scene_1() throws TException {
        UserAddress userAddress = mockUserAddress(10000000001086L);
        userAddressMapper.insertSelective(userAddress);

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);

        GetAllAddressInUserRequest request = JSONParamReader.readFromFile(PATH+"getalladdressinuser/request.json", GetAllAddressInUserRequest.class);
        BaseResponse<GetAllAddressInUserResponse> response = userAddressThriftService.getAllAddressInUser(request);
        Assert.isTrue(response.getCode()==0);
        GetAllAddressInUserResponse data = response.getData();
        List<UserAddressDto> userAddressDtos = data.getUserAddressDtos();
        Assert.isTrue(CollectionUtils.isNotEmpty(userAddressDtos));
        UserAddressDto userAddressDto = userAddressDtos.get(0);
        Assert.isTrue(userAddressDto.getName().equals("张三"));
        Assert.isTrue(userAddressDto.getLatitude().equals("39.123456"));
        Assert.isTrue(userAddressDto.getLongitude().equals("116.123456"));
    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAllAddressInUserV2$Scene_1() throws TException {
        UserAddress userAddress = mockUserAddress(10000000001086L);
        userAddressMapper.insertSelective(userAddress);

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);

        GetAllAddressInUserRequestV2 request = JSONParamReader.readFromFile(PATH+"getalladdressinuser/requestV2.json", GetAllAddressInUserRequestV2.class);
        BaseResponse<GetAllAddressInUserResponse> response = userAddressThriftService.getAllAddressInUserV2(request);
        Assert.isTrue(response.getCode()==0);
        GetAllAddressInUserResponse data = response.getData();
        List<UserAddressDto> userAddressDtos = data.getUserAddressDtos();
        Assert.isTrue(CollectionUtils.isNotEmpty(userAddressDtos));
        UserAddressDto userAddressDto = userAddressDtos.get(0);
        Assert.isTrue(userAddressDto.getName().equals("张三"));
        Assert.isTrue(userAddressDto.getLatitude().equals("39.123456"));
        Assert.isTrue(userAddressDto.getLongitude().equals("116.123456"));
    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAllAddressInUserV2$Scene_2() throws TException {
        UserAddress userAddress = mockUserAddress(10000000001086L);
        userAddressMapper.insertSelective(userAddress);

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);

        GetAllAddressInUserRequestV2 request = JSONParamReader.readFromFile(PATH+"getalladdressinuser/requestV2Scene2.json", GetAllAddressInUserRequestV2.class);
        BaseResponse<GetAllAddressInUserResponse> response = userAddressThriftService.getAllAddressInUserV2(request);
        Assert.isTrue(response.getCode()==0);
        GetAllAddressInUserResponse data = response.getData();
        List<UserAddressDto> userAddressDtos = data.getUserAddressDtos();
        Assert.isTrue(CollectionUtils.isNotEmpty(userAddressDtos));
        UserAddressDto userAddressDto = userAddressDtos.get(0);
        Assert.isTrue(userAddressDto.getName().equals("张三"));
        Assert.isTrue(userAddressDto.getLatitude().equals("39.123456"));
        Assert.isTrue(userAddressDto.getLongitude().equals("116.123456"));
    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAllAddressInUserV2$Keemart() throws TException, NoSuchFieldException, IllegalAccessException {
        UserAddress userAddress = mockUserAddress(10000000001086L);
        userAddressMapper.insertSelective(userAddress);

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);

        // 获取 KeemartAddressBizLineHandler 实例
        KeemartAddressBizLineHandler handler = applicationContext.getBean(KeemartAddressBizLineHandler.class);

        // 使用反射获取 addressTService 字段
        Field addressTServiceField = KeemartAddressBizLineHandler.class.getDeclaredField("addressTService");
        addressTServiceField.setAccessible(true);

        // 保存原始的 addressTService
        AddressTService originalAddressTService = (AddressTService) addressTServiceField.get(handler);

        try {
            // 创建 mock 的 AddressTService
            AddressTService mockAddressTService = Mockito.mock(AddressTService.class);

            // 创建 mock 的返回值
            BaseResponseDTO<QueryUserAddressTResponse> mockResponse = new BaseResponseDTO<>();
            mockResponse.setCode(0);
            mockResponse.setMessage("success");

            QueryUserAddressTResponse data = new QueryUserAddressTResponse();
            List<UserAddressInfo> addressInfoList = new ArrayList<>();

            UserAddressInfo info1 = new UserAddressInfo();
            info1.setAddressId(3L);
            info1.setValid(true);
            addressInfoList.add(info1);

            UserAddressInfo info2 = new UserAddressInfo();
            info2.setAddressId(5L);
            info2.setValid(true);
            addressInfoList.add(info2);

            data.setUserAddressInfoList(addressInfoList);
            mockResponse.setData(data);

            // 设置 mock 行为
            Mockito.when(mockAddressTService.queryValidUserAddress(Mockito.any())).thenReturn(mockResponse);

            // 替换原始的 addressTService
            addressTServiceField.set(handler, mockAddressTService);

            // 执行测试
            GetAllAddressInUserRequestV2 request = JSONParamReader.readFromFile(PATH+"getalladdressinuser/requestV2Keemart.json", GetAllAddressInUserRequestV2.class);
            BaseResponse<GetAllAddressInUserResponse> response = userAddressThriftService.getAllAddressInUserV2(request);
            Assert.isTrue(response.getCode()==0);
            GetAllAddressInUserResponse responseData = response.getData();
            List<UserAddressDto> userAddressDtos = responseData.getUserAddressDtos();
            Assert.isTrue(CollectionUtils.isNotEmpty(userAddressDtos));
            UserAddressDto userAddressDto = userAddressDtos.get(0);
            Assert.isTrue(userAddressDto.getName().equals("张三"));
            Assert.isTrue(userAddressDto.getLatitude().equals("39.123456"));
            Assert.isTrue(userAddressDto.getLongitude().equals("116.123456"));
        } finally {
            // 恢复原始的 addressTService
            addressTServiceField.set(handler, originalAddressTService);
        }
    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAddressPopUpData$Scene_1() throws Exception {

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        commonParam.setAppVersion("2.0.0");
        ApiContextHelper.setCommonParam(commonParam);

        GetAddressPopUpDataRequest request = new GetAddressPopUpDataRequest();
        request.setScene(1);
        request.setUserLongitude("116487500");
        request.setUserLatitude("40008200");
        request.setOpenLocation(true);
        request.setLabelIconVersion(null);


        GetAddressPopUpDataResponse expectedResponse = new GetAddressPopUpDataResponse();

        BaseResponse<GetAddressPopUpDataResponse> response = userAddressThriftService.getAddressPopUpData(request);

        assertNotNull(response);
        assertNotNull(response.getData());
    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAddressPopUpData2$Scene_1() throws Exception {

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        commonParam.setAppVersion("2.0.0");
        ApiContextHelper.setCommonParam(commonParam);

        GetAddressPopUpDataRequest request = new GetAddressPopUpDataRequest();
        request.setScene(1);
        request.setUserLongitude("116487500");
        request.setUserLatitude("40008200");
        request.setOpenLocation(true);
        request.setLabelIconVersion(null);


        GetAddressPopUpDataResponse expectedResponse = new GetAddressPopUpDataResponse();

        BaseResponse<GetAddressPopUpDataResponse> response = userAddressThriftService.getAddressPopUpData2(request);

        assertNotNull(response);
        assertNotNull(response.getData());
    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAddressPopUpData2$Scene_3_NULL() throws Exception {
        UserAddress userAddress = mockUserAddress(10000000001086L);
        userAddressMapper.insertSelective(userAddress);

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        commonParam.setAppVersion("2.0.0");
        ApiContextHelper.setCommonParam(commonParam);

        GetAddressPopUpDataRequest request = new GetAddressPopUpDataRequest();
        request.setScene(3);
        request.setUserLongitude("116487500");
        request.setUserLatitude("40008200");
        request.setOpenLocation(true);
        request.setLabelIconVersion(null);
        request.setClientLastChoose(false);

        GetAddressPopUpDataResponse expectedResponse = new GetAddressPopUpDataResponse();

        BaseResponse<GetAddressPopUpDataResponse> response = userAddressThriftService.getAddressPopUpData2(request);

        assertNotNull(response);
        assertNotNull(response.getData());
        assertNotNull(response.getData().getAddressDtos());
        assertNotNull(response.getData().getAddressDtos().get(0).getLabelIcon());

    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAddressPopUpData2$Scene_3() throws Exception {
        UserAddress userAddress = mockUserAddress(10000000001086L);
        userAddressMapper.insertSelective(userAddress);

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        commonParam.setAppVersion("2.0.0");
        ApiContextHelper.setCommonParam(commonParam);

        GetAddressPopUpDataRequest request = new GetAddressPopUpDataRequest();
        request.setScene(3);
        request.setUserLongitude("116487500");
        request.setUserLatitude("40008200");
        request.setOpenLocation(true);
        request.setLabelIconVersion(1);
        request.setClientLastChoose(false);

        GetAddressPopUpDataResponse expectedResponse = new GetAddressPopUpDataResponse();

        BaseResponse<GetAddressPopUpDataResponse> response = userAddressThriftService.getAddressPopUpData2(request);

        assertNotNull(response);
        assertNotNull(response.getData());
        assertNotNull(response.getData().getAddressDtos());
        assertNotNull(response.getData().getAddressDtos().get(0).getLabelIcon());
        Assert.isTrue(response.getData().getAddressDtos().get(0).getLabelIcon().equals("https://p0.meituan.net/picturesupload/06de2e2e90b76860014626fe525f7d6e1123.png"));
    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAddressPopUpData2$Scene_4() throws Exception {

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        commonParam.setAppVersion("2.0.0");
        ApiContextHelper.setCommonParam(commonParam);

        GetAddressPopUpDataRequest request = new GetAddressPopUpDataRequest();
        request.setScene(4);
        request.setUserLongitude("116487500");
        request.setUserLatitude("40008200");
        request.setOpenLocation(true);
        request.setLabelIconVersion(null);


        BaseResponse<GetAddressPopUpDataResponse> response = userAddressThriftService.getAddressPopUpData2(request);

        assertNotNull(response);
        assertNotNull(response.getData());
    }

    @Test
    @SailorMocker(value = PATH + "getalladdressinuser/mock.json")
    public void testGetAddressPopUpData2$Scene_5() throws Exception {

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001086L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        commonParam.setAppVersion("2.0.0");
        ApiContextHelper.setCommonParam(commonParam);

        GetAddressPopUpDataRequest request = new GetAddressPopUpDataRequest();
        request.setScene(5);
        request.setUserLongitude("116487500");
        request.setUserLatitude("40008200");
        request.setOpenLocation(true);
        request.setLabelIconVersion(null);


        BaseResponse<GetAddressPopUpDataResponse> response = userAddressThriftService.getAddressPopUpData2(request);

        assertNotNull(response);
        assertNotNull(response.getData());
    }

    @Test
    public void testGetUserAddress() throws TException, GeneralSecurityException {
        UserAddress userAddress = mockUserAddress(10000000001085L);
        userAddressMapper.insertSelective(userAddress);

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001085L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);

        GetUserAddressRequest request = new GetUserAddressRequest();
        request.setAddressId(String.valueOf(userAddress.getId()));
        BaseResponse<GetUserAddressResponse> response = userAddressThriftService.getUserAddress(request);
        Assert.isTrue(response.getCode()==0);
        GetUserAddressResponse addressResponse = response.getData();
        Assert.isTrue(Objects.nonNull(addressResponse));
        UserAddressDto userAddressDto = addressResponse.getUserAddressDto();
        Assert.isTrue(Objects.nonNull(userAddressDto));
        Assert.isTrue(userAddressDto.getName().equals("张三"));
        Assert.isTrue(userAddressDto.getLatitude().equals("39.123456"));
        Assert.isTrue(userAddressDto.getLongitude().equals("116.123456"));

    }

    @Test
    public void testGetUserAddressV2() throws TException, GeneralSecurityException {
        UserAddress userAddress = mockUserAddress(10000000001085L);
        userAddressMapper.insertSelective(userAddress);

        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001085L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);

        GetUserAddressRequest request = new GetUserAddressRequest();
        request.setAddressId(String.valueOf(userAddress.getId()));
        BaseResponse<GetUserAddressResponse> response = userAddressThriftService.getUserAddressV2(request);
        Assert.isTrue(response.getCode()==0);
        GetUserAddressResponse addressResponse = response.getData();
        Assert.isTrue(Objects.nonNull(addressResponse));
        UserAddressDto userAddressDto = addressResponse.getUserAddressDto();
        Assert.isTrue(Objects.nonNull(userAddressDto));
        Assert.isTrue(userAddressDto.getName().equals("张三"));
        Assert.isTrue(userAddressDto.getLatitude().equals("39.123456"));
        Assert.isTrue(userAddressDto.getLongitude().equals("116.123456"));

        Assert.isNull(userAddressDto.getPhone());
        Assert.isNull(userAddressDto.getUnitNumber());
        Assert.isNull(userAddressDto.getBuildingNumber());
        Assert.isNull(userAddressDto.getAddressDetail());
        Assert.isNull(userAddressDto.getAddressLocation());
    }

    @Test
    public void testGetNamePhoneList() throws TException {
        ApiCommonParam commonParam = new ApiCommonParam();
        commonParam.setUserId(10000000001084L);
        commonParam.setCityId("810001");
        commonParam.setRegion("HK");
        ApiContextHelper.setCommonParam(commonParam);

        UserAddress userAddress = mockUserAddress(10000000001084L);
        userAddressMapper.insertSelective(userAddress);
        UserAddress userAddress2 = mockUserAddress(10000000001084L);
        userAddressMapper.insertSelective(userAddress);

        GetNamePhoneRequest request = new GetNamePhoneRequest();
        request.setUserId(10000000001084L);
        BaseResponse<List<NamePhoneItem>> response = userAddressThriftService.getNamePhoneList(request);
        Assert.notNull(response);
        List<NamePhoneItem> list = response.getData();
        Assert.isTrue(CollectionUtils.isNotEmpty(list) && list.size()==1);
    }

    private UserAddress mockUserAddress(long userId) {
        UserAddress userAddress = new UserAddress();
        userAddress.setUserId(userId);
        userAddress.setName("张三");
        userAddress.setGenderId((byte) 1);
        userAddress.setInterCode("86");
        userAddress.setPhone("13812345678");
        userAddress.setAddressName("某某小区");
        userAddress.setHouseNumber("123号");
        userAddress.setUnitNumber("2单元");
        userAddress.setBuildingNumber("1期");
        userAddress.setAddressLocation("某某城市");
        userAddress.setLatitude("39.123456");
        userAddress.setLongitude("116.123456");
        userAddress.setAddressSource(1);
        userAddress.setAdminList("[{\"name\":\"810000\",\"level\":1},{\"name\":\"810001\",\"level\":2},{\"name\":\"8100019\",\"level\":3}]\n");
        userAddress.setInternational("{\"r\":\"HK\",\"t\":\"GMT+08:00\",\"l\":\"zh-HK\"}\n");
        userAddress.setLastUseTime(System.currentTimeMillis());
        userAddress.setCtime(System.currentTimeMillis());
        userAddress.setUtime(System.currentTimeMillis());
        userAddress.setValid(true);
        userAddress.setUnitNumberEncrypt("AwQAAABJAgAAAAI7muCQAAAAPCuGJoKB5zjXIgXAjOkCw8S6QX9uk8rf6zyPWvv8BJ/JLO47fxY25iETWMDx2G+s4oJEQAk7zqbwIVLrOgAAAB0ZCpZVRT0/8fUY1z4q+wwlBJ/dSeLwpyVUNApoFw==");
        userAddress.setBuildingNumberEncrypt("");
        userAddress.setPhoneToken("11100_TSl5I/9PXoNbYiZlfB0VSatpPy2U0g+JH1U7qZ00PL8=0466");
        userAddress.setPhoneEncrypt("AwQAAABJAgAAAAM7mt18AAAAPP1potzdVZIVSbpj/yiLaHSpv83rrAfJcTTXle0BcNgPd3wC9MsRvWhSasKCLdjBeql7N3gorADAVMXWUAAAACdFmq35076dD3lLAevZWnbKsVsLIoOH/3rjW8fRQ2GBeT20x7AmvZo=");
        userAddress.setStructType(AddressStructTypeEnum.NOT_STRUCT_TYPE.getCode());
        userAddress.setAddressDetail("详细地址信息");
        String extra = "{\"imgs\":[],\"locale\":\"zh-HK\",\"remark\":\"\",\"scenes\":2,\"mapPoiId\":\"1363722238255169591\",\"labelType\":3,\"mapSource\":\"meituan\",\"mapPoiType\":1,\"deliveryType\":0,\"addressStruct\":{\"street\":\"望京\",\"premise\":\"線;觀塘線\",\"province\":\"香港\",\"subDistrict\":\"\",\"hasRawStreet\":false,\"streetNumber\":\"小街\",\"hasRawStreetNumber\":false},\"customLabelName\":\"\",\"deliveryLocationType\":0}";
        userAddress.setExtra(extra);
        return userAddress;
    }

    private void insertMockSchema_BR() {
        UserAddressSchema schema = new UserAddressSchema();
        schema.setRegion("BR");
        schema.setSchemaJson("{\n" +
                "    \"name\": \"Brazil\",\n" +
                "    \"isStructRegion\": 1,\n" +
                "    \"isEditPin\": \t1,\n" +
                "    \"locationStyle\": \"like_address_title\",\n" +
                "    \"showAddressTitleStar\": 1,\n" +
                "    \"combinedAddressBriefTemplate\": \"{premise/subPremise/mainText}, {streetName}, {streetNumber}, {city}, {province}\",\n" +
                "    \"combinedAddressDetailTemplate\": \"{block}, {unitOrFloor}, {aptNumber/Company}, {avenue/way}\",\n" +
                "    \"byRegionCommand\": {\n" +
                "        \"fields\": [\n" +
                "            [\n" +
                "                {\n" +
                "                    \"defaultTitle\": \"Street name\",\n" +
                "                    \"i18nKeyForTitle\": \"address_street_namer_note\",\n" +
                "                    \"param\": \"streetName\",\n" +
                "                    \"poiRelation\": \"{street}\",\n" +
                "                    \"necessary\": true,\n" +
                "                    \"maxLength\": 100,\n" +
                "    \t\t\t\t\t\t\t\t\"allowedToFold\": 1,\n" +
                "                    \"enableSkipCheck\": 0,\n" +
                "                    \"skipText\": \"\"\n" +
                "                }\n" +
                "            ],\n" +
                "            [\n" +
                "                {\n" +
                "                    \"defaultTitle\": \"Block\",\n" +
                "                    \"i18nKeyForTitle\": \"address_addresspage_block\",\n" +
                "                    \"param\": \"block\",\n" +
                "                    \"poiRelation\": \"{district}\",\n" +
                "                    \"necessary\": true,\n" +
                "                    \"maxLength\": 50,\n" +
                "    \t\t\t\t\t\t\t\t\"allowedToFold\": 1,\n" +
                "                    \"enableSkipCheck\": 0,\n" +
                "                    \"skipText\": \"\"\n" +
                "                }\n" +
                "            ],\n" +
                "            [\n" +
                "                {\n" +
                "                    \"defaultTitle\": \"Street number\",\n" +
                "                    \"i18nKeyForTitle\": \"address_street_number_note\",\n" +
                "                    \"param\": \"streetNumber\",\n" +
                "                    \"poiRelation\": \"{streetNumber}\",\n" +
                "                    \"necessary\": true,\n" +
                "                    \"maxLength\": 50,\n" +
                "    \t\t\t\t\t\t\t\t\"allowedToFold\": 0,\n" +
                "                    \"enableSkipCheck\": 1,\n" +
                "                    \"skipText\": \"address_no_street_number\"\n" +
                "                }\n" +
                "            ],\n" +
                "            [\n" +
                "                {\n" +
                "                    \"defaultTitle\": \"Additional direction\",\n" +
                "                    \"i18nKeyForTitle\": \"address_addresspage_additional\",\n" +
                "                    \"param\": \"additionalDirection\",\n" +
                "                    \"poiRelation\": \"\",\n" +
                "                    \"necessary\": true,\n" +
                "                    \"maxLength\": 100,\n" +
                "    \t\t\t\t\t\t\t\t\"allowedToFold\": 0,\n" +
                "                    \"enableSkipCheck\": 1,\n" +
                "                    \"skipText\": \"address_no_detail\"\n" +
                "                }\n" +
                "            ]\n" +
                "        ]\n" +
                "    },\n" +
                "    \"regionDefaultStructType\": 100,\n" +
                "    \"hideRemarkInfo\": 1,\n" +
                "    \"addressType\": []\n" +
                "}");
        schema.setValid(true);
        schema.setCtime(System.currentTimeMillis());
        schema.setUtime(System.currentTimeMillis());
        userAddressSchemaMapper.insertSelective(schema);
    }
}