package com.sankuai.sailortrade.address.server.converter;

import com.alibaba.fastjson.JSON;
import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import com.sankuai.sailortrade.address.client.user.response.snapshot.SnapshotDto;
import com.sankuai.sailortrade.address.client.user.response.snapshot.UserAddressSnapshotDto;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.server.bo.AddressExtra;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressDetailsV2;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.converter.ConverterHelper;
import com.sankuai.sailortrade.address.server.dto.UserAddressSnapshotCacheDTO;
import com.sankuai.sailortrade.address.server.enums.ImgItem;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressSchemaServiceImpl;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.security.GeneralSecurityException;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.sankuai.sailortrade.address.server.constant.UserAddressSchemaConstant.*;

@Slf4j
@Component
public class UserAddressSnapshotConvert {

    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;

    @Autowired
    private ConfigClient configClient;

    @Autowired
    private UserAddressSchemaServiceImpl userAddressSchemaService;

    public List<UserAddressSnapshotDto> transCacheToSnapshotDtoList(Collection<UserAddressSnapshotCacheDTO> cacheDTOList) {
        if (CollectionUtils.isEmpty(cacheDTOList)) {
            return Lists.newArrayList();
        }
        return cacheDTOList.stream().map(this::transCacheToSnapshotDto).collect(Collectors.toList());
    }

    public UserAddressSnapshotDto transCacheToSnapshotDto(UserAddressSnapshotCacheDTO cacheDTO) {
        if (Objects.isNull(cacheDTO)) {
            return null;
        }
        UserAddressSnapshotDto dto = new UserAddressSnapshotDto();
        dto.setId(cacheDTO.getId());
        dto.setAddressSnapshotCode(cacheDTO.getAddressSnapshotCode());
        dto.setAddressId(cacheDTO.getAddressId());
        dto.setLatitude(cacheDTO.getLatitude());
        dto.setLongitude(cacheDTO.getLongitude());
        dto.setInterCode(cacheDTO.getInterCode());
        dto.setUserId(cacheDTO.getUserId());
        dto.setName(cacheDTO.getName());
        dto.setAddressName(cacheDTO.getAddressName());
        dto.setStructType(cacheDTO.getStructType());
        dto.setCtime(cacheDTO.getCtime());
        dto.setUtime(cacheDTO.getUtime());
        dto.setHouseNumber(cacheDTO.getHouseNumber());
        dto.setInternational(cacheDTO.getInternational());

        List<AddressAdmin> addressAdminList = JSON.parseArray(cacheDTO.getAdminList(), AddressAdmin.class);
        dto.setAddressAdminList(addressAdminList);
        dto.setExtra(buildExtra(cacheDTO.getExtra(), addressAdminList));
        dto.setOrderExtra(buildOrderExtra(cacheDTO.getExtra(), addressAdminList));
        dto.setBizLine(cacheDTO.getBizLine());
        dto.setCustomerType(cacheDTO.getCustomerType());
        dto.setRegion(cacheDTO.getRegion());

        try {
            String phone = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, cacheDTO.getPhoneEncrypt());
            String unitNumber = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, cacheDTO.getUnitNumberEncrypt());
            String buildingNumber = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, cacheDTO.getBuildingNumberEncrypt());
            String addressDetail = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, cacheDTO.getAddressDetail());
            String addressLocation = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, cacheDTO.getAddressLocationEncrypt());
            String detailsV2 = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.DETAILS_V2_KEY_NAME, cacheDTO.getDetailsV2Encrypt());
            String combinedAddressBrief = userAddressSchemaService.formatAddress(UserAddressDetailsV2.fromJson(detailsV2), cacheDTO.getRegion(), structTypeMap.get(cacheDTO.getStructType()), COMBINED_ADDRESS_BRIEF_TEMPLATE, cacheDTO.getExtra());
            String combinedAddressDetail = userAddressSchemaService.formatAddress(UserAddressDetailsV2.fromJson(detailsV2), cacheDTO.getRegion(), structTypeMap.get(cacheDTO.getStructType()), COMBINED_ADDRESS_DETAIL_TEMPLATE, null);
            dto.setPhone(phone);
            dto.setUnitNumber(unitNumber);
            dto.setBuildingNumber(buildingNumber);
            dto.setAddressDetail(addressDetail);
            dto.setAddressLocation(addressLocation);
            dto.setDetailsV2(detailsV2);
            dto.setCombinedAddressBrief(combinedAddressBrief);
            dto.setCombinedAddressDetail(combinedAddressDetail);
        } catch (GeneralSecurityException e) {
            log.error("#BaseUserAddressSnapshotConvert.transCacheToSnapshotDto#exception, cacheDTO={}", cacheDTO, e);
        }
        return dto;
    }

    public UserAddressSnapshotCacheDTO transSnapshotToCache(UserAddressSnapshot snapshot) {
        if (Objects.isNull(snapshot)) {
            return null;
        }
        UserAddressSnapshotCacheDTO cacheDTO = new UserAddressSnapshotCacheDTO();
        cacheDTO.setId(snapshot.getId());
        cacheDTO.setAddressSnapshotCode(snapshot.getAddressSnapshotCode());
        cacheDTO.setAddressId(snapshot.getAddressId());
        cacheDTO.setUserId(snapshot.getUserId());
        cacheDTO.setName(snapshot.getName());
        cacheDTO.setGenderId(snapshot.getGenderId());
        cacheDTO.setInterCode(snapshot.getInterCode());
        cacheDTO.setAddressName(snapshot.getAddressName());
        cacheDTO.setHouseNumber(snapshot.getHouseNumber());
        cacheDTO.setLatitude(snapshot.getLatitude());
        cacheDTO.setLongitude(snapshot.getLongitude());
        cacheDTO.setAddressSource(snapshot.getAddressSource());
        cacheDTO.setAdminList(snapshot.getAdminList());
        cacheDTO.setInternational(snapshot.getInternational());
        cacheDTO.setExtra(snapshot.getExtra());
        cacheDTO.setStructType(snapshot.getStructType());
        cacheDTO.setAddressLocationEncrypt(snapshot.getAddressLocationEncrypt());
        cacheDTO.setBuildingNumberEncrypt(snapshot.getBuildingNumberEncrypt());
        cacheDTO.setUnitNumberEncrypt(snapshot.getUnitNumberEncrypt());
        cacheDTO.setPhoneEncrypt(snapshot.getPhoneEncrypt());
        cacheDTO.setAddressDetail(snapshot.getAddressDetail());
        cacheDTO.setCtime(snapshot.getCtime());
        cacheDTO.setUtime(snapshot.getUtime());
        cacheDTO.setBizLine(snapshot.getBizLine());
        cacheDTO.setCustomerType(snapshot.getCustomerType());
        cacheDTO.setRegion(snapshot.getRegion());
        cacheDTO.setDetailsV2Encrypt(snapshot.getDetailsV2Encrypt());
        return cacheDTO;
    }

    private String buildOrderExtra(String extra, List<AddressAdmin> addressAdminList) {
        AddressExtra labelImgExtra = Optional.ofNullable(Jsons.parse(extra, AddressExtra.class)).orElse(new AddressExtra());
        List<ImgItem> currentImgs = CollectionUtils.isNotEmpty(labelImgExtra.getImgs()) ? labelImgExtra.getImgs() : Lists.newArrayList();
        Integer labelType = labelImgExtra.getLabelType();
        String labelName = "";
        String labelIcon = "";
        if (Objects.nonNull(labelType) && labelType > 0) {
            labelName = ConverterHelper.buildLabelName(labelType, labelImgExtra.getCustomLabelName());
            labelIcon = configClient.getLabelType2Icon().get(labelType);
        }
        return ConverterHelper.buildOrderExtra(extra, currentImgs, labelName, labelIcon, configClient.getBlackImgUrls(), addressAdminList);
    }

    private String buildExtra(String extra, List<AddressAdmin> addressAdminList) {
        UserAddressBo userAddressBo = new UserAddressBo();
        userAddressBo.setExtra(extra);
        userAddressBo.setAddressAdminList(addressAdminList);
        return ConverterHelper.castExtra(userAddressBo);
    }

    public SnapshotDto trans2SnapshotDto(UserAddress userAddress) throws GeneralSecurityException {
        SnapshotDto dto = new SnapshotDto();
        dto.setAddressSnapshotCode(userAddress.getAddressSnapshotCode());
        dto.setPhone(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, userAddress.getPhoneEncrypt())));
        dto.setUnitNumber(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, userAddress.getUnitNumberEncrypt())));
        dto.setBuildingNumber(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, userAddress.getBuildingNumberEncrypt())));
        dto.setAddressLocation(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, userAddress.getAddressLocationEncrypt())));
        dto.setAddressDetail(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, userAddress.getAddressDetail())));
        dto.setDetailsV2(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.DETAILS_V2_KEY_NAME, userAddress.getDetailsV2Encrypt())));

        return dto;
    }

    public SnapshotDto trans2SnapshotDto(UserAddressSnapshot snapshot) throws GeneralSecurityException {
        SnapshotDto dto = new SnapshotDto();
        dto.setAddressSnapshotCode(snapshot.getAddressSnapshotCode());
        dto.setPhone(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, snapshot.getPhoneEncrypt())));
        dto.setUnitNumber(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, snapshot.getUnitNumberEncrypt())));
        dto.setBuildingNumber(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, snapshot.getBuildingNumberEncrypt())));
        dto.setAddressLocation(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, snapshot.getAddressLocationEncrypt())));
        dto.setAddressDetail(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, snapshot.getAddressDetail())));
        dto.setDetailsV2(defaultString(addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.DETAILS_V2_KEY_NAME, snapshot.getDetailsV2Encrypt())));

        return dto;
    }

    private static String defaultString(String value) {
        return value == null ? "" : value;
    }
}
