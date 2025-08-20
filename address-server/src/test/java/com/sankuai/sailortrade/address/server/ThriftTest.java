//package com.sankuai.sailortrade.address.server;
//
//import com.google.common.collect.Maps;
//import com.meituan.mtrace.TraceParam;
//import com.meituan.mtrace.Tracer;
//import com.sankuai.sailortrade.address.client.base.BaseResponse;
//import com.sankuai.sailortrade.address.client.shop.dto.ShopAddressDto;
//import com.sankuai.sailortrade.address.client.shop.request.GetShopAddressFromMasterRequest;
//import com.sankuai.sailortrade.address.client.shop.request.GetShopAddressRequest;
//import com.sankuai.sailortrade.address.client.shop.request.SaveOrUpdateShopAddressRequest;
//import com.sankuai.sailortrade.address.client.shop.response.GetShopAddressResponse;
//import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
//import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
//import com.sankuai.sailortrade.address.client.user.request.GetAllAddressInUserRequest;
//import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
//import com.sankuai.sailortrade.address.client.user.response.GetAllAddressInUserResponse;
//import com.sankuai.sailortrade.address.client.user.response.SaveOrUpdateUserAddressResponse;
//import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
//import com.sankuai.sailortrade.address.server.shop.ShopAddressThriftServiceImpl;
//import com.sankuai.sailortrade.address.server.task.once.UserAddressAddAdminList;
//import com.sankuai.sailortrade.address.server.task.once.param.UserAddressAddAdminListParam;
//import com.sankuai.sailortrade.address.server.thrift.impl.UserAddressThriftServiceImpl;
//import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
//import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.thrift.TException;
//import org.junit.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import javax.annotation.Resource;
//import java.time.Instant;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//import static com.sankuai.sailortrade.address.server.constant.UserAddressConstant.GetAllAddressInUserScene_Address_Manager;
//
///**
// * @author : panzm
// * Created on 2023/1/1
// */
//@Slf4j
//public class ThriftTest  extends BaseTest{
//    @Autowired
//    private UserAddressThriftServiceImpl userAddressThriftService;
//
//    @Autowired
//    private ShopAddressThriftServiceImpl shopAddressThriftService;
//
//    @Autowired
//    private UserAddressMapper userAddressMapper;
//    @Resource
//    private UserAddressAddAdminList userAddressAddAdminList;
//
//    private long userId = 123L;
//    @Test
//    public void testShopAddress() throws TException {
//        SaveOrUpdateShopAddressRequest request = new SaveOrUpdateShopAddressRequest();
//        ShopAddressDto shopAddress = new ShopAddressDto();
//        shopAddress.setShopId(111L);
//        shopAddress.setAddressName("xsldlfwefwefwed");
//        shopAddress.setLatitude("123456");
//        shopAddress.setLongitude("233435");
//        shopAddress.setSecondCityId(33);
//        shopAddress.setThirdCityId(44);
//        Map<String, String> addressNameI18n = Maps.newHashMap();
//        addressNameI18n.put("en", "xxx");
//        addressNameI18n.put("default", "xsldlfwefwefwed");
//        shopAddress.setAddressNameI18n(addressNameI18n);
//        request.setShopAddress(shopAddress);
//        shopAddressThriftService.saveOrUpdateShopAddress(request);
//
//        GetShopAddressFromMasterRequest getShopAddressRequest = new GetShopAddressFromMasterRequest();
//        getShopAddressRequest.setShopId(111L);
//        getShopAddressRequest.setMasterScene(1001);
//        BaseResponse<GetShopAddressResponse> getShopAddressResponse = shopAddressThriftService.getShopAddressFromMaster(getShopAddressRequest);
//        System.out.println(getShopAddressResponse);
//    }
//    @Test
//    public void test(){
//        SaveOrUpdateUserAddressRequest request = new SaveOrUpdateUserAddressRequest();
//        UserAddressDto userAddressDto = new UserAddressDto();
//        userAddressDto.setName("召回商家CXO");
//        // userAddressDto.setGenderId((byte)1);
//        userAddressDto.setInterCode("852");
//        userAddressDto.setPhone("45678912");
//        userAddressDto.setHouseNumber("门牌号呀");
//        userAddressDto.setAddressLocation("可召回商家3-AddressLocation");
//        userAddressDto.setAddressName("可召回商家3-AddressName");
//        List<AddressAdmin> addressAdminList = new ArrayList<>();
//        AddressAdmin addressAdmin= new AddressAdmin();
//        addressAdmin.setLevel(1);
//        addressAdmin.setDesc("sheng");
//        addressAdmin.setName("省");
//        addressAdminList.add(addressAdmin);
//        userAddressDto.setAddressAdminList(addressAdminList);
//        userAddressDto.setExtra("{\"scenes\":1 ,\"addressMapSource\":\"gaode\"}");
//        userAddressDto.setAddressSource(1);
//        request.setUserAddress(userAddressDto);
//        request.setOperateType(1);
//        request.setShopId(null);
//        request.setUserLatitude("23.3");
//        request.setUserLongitude("23.33");
//        request.setCheckDistanceFlag(1);
//        request.setMansionChange(false);
//        ApiCommonParam commonParamData = new ApiCommonParam();
//        commonParamData.setUserId(10000000001340L);
//        commonParamData.setLocale("zh-CN");
//        commonParamData.setRegion("hk");
//        commonParamData.setTimeZone("+08:30");
//        commonParamData.setAppVersion("1.4.100");
//        ApiContextHelper.setCommonParam(commonParamData);
//        try {
//            // userAddressDto.setLatitude("22.330854903571748");
//            // userAddressDto.setLongitude("114.15654292803083");
//
//            userAddressDto.setLatitude("22.332561204467552");
//            userAddressDto.setLongitude("114.17138425942537");
//
//             BaseResponse<SaveOrUpdateUserAddressResponse> response = userAddressThriftService.saveOrUpdateUserAddress(request);
//             System.out.println(response);
//
//
//            // 更新
//            // userAddressDto.setAddressId(Long.valueOf(response.getData().getAddressId()));
//            // userAddressDto.setName("1111111");
//            // userAddressThriftService.updateUserAddress(request);
//
//            //删除
//            // DeleteUserAddressRequest deleteRequest = new DeleteUserAddressRequest();
//            // deleteRequest.setUserId(userId);
//            // deleteRequest.setAddressId(response.getData().getAddressId());
//            // userAddressThriftService.deleteUserAddress(deleteRequest);
//
//            //查询
//            // GetUserAddressRequest getUserAddressRequest = new GetUserAddressRequest();
//            // getUserAddressRequest.setUserId(userId);
//            // getUserAddressRequest.setAddressId("15");
//            // BaseResponse<GetUserAddressResponse> userAddress = userAddressThriftService.getUserAddress(getUserAddressRequest);
//            // System.out.println(userAddress);
//
//            // 推荐
//            // GetRecommendAddressRequest recommendAddressRequest = new GetRecommendAddressRequest();
//            // recommendAddressRequest.setLatitude("40022900");
//            // recommendAddressRequest.setLongitude("126472021");
//            // BaseResponse<GetRecommendAddressResponse> recommendAddress = userAddressThriftService.getRecommendAddress(recommendAddressRequest);
//            // System.out.println(recommendAddress);
////            TraceParam traceParam = new TraceParam();
////            traceParam.setTraceId("111111111111");
////            Tracer.serverRecv(traceParam);
////            // 获取list
////            GetAllAddressInUserRequest getAllAddressInUserRequest = new GetAllAddressInUserRequest();
////            getAllAddressInUserRequest.setScene(GetAllAddressInUserScene_Address_Manager);
////            getAllAddressInUserRequest.setShopId(3L);
////            getAllAddressInUserRequest.setUserLatitude("40.022900");
////            getAllAddressInUserRequest.setUserLongitude("126.472021");
////            long begin = Instant.now().toEpochMilli();
////            BaseResponse<GetAllAddressInUserResponse> allAddressInUser = userAddressThriftService.getAllAddressInUser(getAllAddressInUserRequest);
////            System.out.println("fffffff"+ (Instant.now().toEpochMilli()-begin));
////            System.out.println(allAddressInUser);
//
//        } catch (TException e) {
//            e.printStackTrace();
//        }
//    }
//
//
//    @Test
//    public void craneTest(){
//        UserAddressAddAdminListParam param = new UserAddressAddAdminListParam();
//        param.setBeginId(1954);
//        param.setEndId(1956);
//        param.setLimit(10);
//        param.setReallyDo(true);
//        userAddressAddAdminList.addAdminList(param);
//    }
//
//}
