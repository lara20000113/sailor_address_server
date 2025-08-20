package com.sankuai.sailortrade.address.server.service;

import com.sankuai.sailortrade.address.client.user.dto.NamePhoneItem;
import com.sankuai.sailortrade.address.client.user.request.RelocationAddressRequest;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.client.user.response.*;
import com.sankuai.sailortrade.address.server.bo.SaveUserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import org.apache.thrift.TException;

import java.security.GeneralSecurityException;
import java.util.List;

public interface UserAddressService {

    SaveOrUpdateUserAddressResponse saveOrUpdateUserAddress(SaveUserAddressBo saveUserAddressBo);

    SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressWithSnapshot(SaveUserAddressBo saveUserAddressBo) throws TException;

    SaveOrUpdateUserAddressResponse saveOrUpdateUserAddressWithSnapshotV2(SaveOrUpdateUserAddressRequest request) throws TException, GeneralSecurityException;

    void deleteUserAddress(Long addressId, Long userId);

    UserAddressBo getUserAddress(long addressId, long userId) throws GeneralSecurityException;

    UserAddressBo getRecommendAddress(Long userId, Long shopId, String latitude, String longitude, Integer orderSource, Integer cityId, String region);

    List<UserAddressBo> getAllAddressInUser(Long userId, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource);
    List<UserAddressBo> getAllAddressInUserV2(Long userId, Integer scene, Long shopId, String userLatitude, String userLongitude, Integer orderSource, String bizLine, Long poiId, Integer labelIconVersion) throws TException;

    GetAddressPopUpDataResponse getAddressPopUpData(Integer scene, String userLatitude, String userLongitude,  Boolean clientLastChoose, Integer labelIconVersion) throws TException;
    GetAddressPopUpDataResponse getAddressPopUpData2(Integer scene, String userLatitude, String userLongitude, Boolean clientLastChoose, Boolean openLocation, boolean newStyle, Integer labelIconVersion) throws TException;

    UserAddressBo getUserAddressInDistance(String latitude, String longitude);

    GetNearbyShopResponse getNearbyShop(String userLatitude, String userLongitude);

    JudgeServiceAreaResponse judgeServiceArea(String userLatitude, String userLongitude);

    List<NamePhoneItem> getNamePhoneList(long userId);

    RelocationAddressResponse compareLbsAndRelocateBestAddr(RelocationAddressRequest request);
}
