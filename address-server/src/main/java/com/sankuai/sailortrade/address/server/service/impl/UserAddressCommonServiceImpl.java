package com.sankuai.sailortrade.address.server.service.impl;

import com.sankuai.sailortrade.address.client.user.response.snapshot.SnapshotDto;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.constant.CommonConstant;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.dao.UserAddressSnapshotDao;
import com.sankuai.sailortrade.address.server.dto.UserAddressSnapshotCacheDTO;
import com.sankuai.sailortrade.address.server.service.UserAddressCommonService;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class UserAddressCommonServiceImpl implements UserAddressCommonService {

    @Autowired
    private UserAddressSnapshotDao userAddressSnapshotDao;

    @Autowired
    private UserAddressDao userAddressDao;

    @Autowired
    private UserAddressSnapshotQuery userAddressSnapshotQuery;

    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;

    public boolean snapshotBcpDiff(long addressId) {
        UserAddress userAddress = userAddressDao.getById(addressId);
        if (Objects.isNull(userAddress) || StringUtils.isBlank(userAddress.getAddressSnapshotCode())) {
            return true;
        }
        String snapshotCode = userAddress.getAddressSnapshotCode();
        UserAddressSnapshot snapshot = userAddressSnapshotDao.selectBySnapshotCode(snapshotCode);
        if (Objects.isNull(snapshot)) {
            log.warn("UserAddressSnapshotServiceImpl snapshotBcpDiff snapshot is null, address:{}", userAddress);
            return false;
        }

        // 1.比对地址表和快照表
        if (!diffSnapshotDB(userAddress, snapshot)) {
            log.warn("UserAddressSnapshotServiceImpl snapshotBcpDiff diffSnapshotDB false, userAddress:{}, snapshot:{}", userAddress, snapshot);
            return false;
        }

        // 2.快照与缓存
        Map<String, UserAddressSnapshotCacheDTO> sqMap = userAddressSnapshotQuery.queryFromSquirrel(Collections.singletonList(snapshotCode));
        UserAddressSnapshotCacheDTO sqCacheDto = sqMap.getOrDefault(snapshotCode, null);
        if (!diffSnapshotCache(sqCacheDto, snapshot)) {
            log.warn("UserAddressSnapshotServiceImpl snapshotBcpDiff diffSnapshotSq false, userAddressSnapshotCacheDTO:{}, snapshot:{}", sqCacheDto, snapshot);
            return false;
        }
        Map<String, UserAddressSnapshotCacheDTO> cellMap = userAddressSnapshotQuery.queryFromCellar(Collections.singletonList(snapshotCode));
        UserAddressSnapshotCacheDTO cellarDto = cellMap.getOrDefault(snapshotCode, null);
        if (!diffSnapshotCache(cellarDto, snapshot)) {
            log.warn("UserAddressSnapshotServiceImpl snapshotBcpDiff diffSnapshotSq false, userAddressSnapshotCacheDTO:{}, snapshot:{}", cellarDto, snapshot);
            return false;
        }

        //3.快照与tokenService
        Map<String, SnapshotDto> tokenMap = userAddressSnapshotQuery.queryFromTokenService(Collections.singletonList(snapshotCode));
        SnapshotDto tokenDto = tokenMap.getOrDefault(snapshotCode, null);
        if (!diffSnapshotToken(tokenDto, snapshot)) {
            return false;
        }

        return true;
    }

    private boolean diffSnapshotCache(UserAddressSnapshotCacheDTO cacheDTO, UserAddressSnapshot snapshot) {
        if (Objects.isNull(cacheDTO)) {
            log.info("#UserAddressSnapshotServiceImpl.diffSnapshotCache# cacheDTO is null, snapshotCode:{}", snapshot.getAddressSnapshotCode());
            return true;
        }
        UserAddress userAddress = new UserAddress();
        BeanUtils.copyProperties(cacheDTO, userAddress);
        return diffSnapshotDB(userAddress, snapshot);
    }

    private boolean diffSnapshotToken(SnapshotDto cacheDTO, UserAddressSnapshot snapshot) {
        if (Objects.isNull(cacheDTO)) {
            log.info("#UserAddressSnapshotServiceImpl.diffSnapshotToken# cacheDTO is null, snapshotCode:{}", snapshot.getAddressSnapshotCode());
            return false;
        }
        replaceNullWithEmptyString(cacheDTO);
        try {
            String phone = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.PHONE_KEY_NAME, snapshot.getPhoneEncrypt());
            String unitNumber = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.UNIT_NUMBER_KEY_NAME, snapshot.getUnitNumberEncrypt());
            String buildingNumber = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.BUILDING_NUMBER_KEY_NAME, snapshot.getBuildingNumberEncrypt());
            String addressLocation = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, snapshot.getAddressLocationEncrypt());
            String addressDetail = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, snapshot.getAddressDetail());
            return Objects.equals(cacheDTO.getAddressSnapshotCode(), snapshot.getAddressSnapshotCode()) &&
                    Objects.equals(cacheDTO.getAddressDetail(), addressDetail) &&
                    Objects.equals(cacheDTO.getAddressLocation(), addressLocation) &&
                    Objects.equals(cacheDTO.getBuildingNumber(), buildingNumber) &&
                    Objects.equals(cacheDTO.getUnitNumber(), unitNumber) &&
                    Objects.equals(cacheDTO.getPhone(), phone);
        } catch (Exception e) {
            log.error("#UserAddressSnapshotServiceImpl.diffSnapshotToken# error, snapshotCode:{}", snapshot.getAddressSnapshotCode(), e);
            return false;
        }
    }

    public static void replaceNullWithEmptyString(SnapshotDto dto) {
        if (dto == null) {
            return;
        }

        dto.setPhone(defaultString(dto.getPhone()));
        dto.setAddressLocation(defaultString(dto.getAddressLocation()));
        dto.setUnitNumber(defaultString(dto.getUnitNumber()));
        dto.setBuildingNumber(defaultString(dto.getBuildingNumber()));
        dto.setAddressDetail(defaultString(dto.getAddressDetail()));
    }

    private static String defaultString(String value) {
        return value == null ? "" : value;
    }

    private boolean diffSnapshotDB(UserAddress userAddress, UserAddressSnapshot snapshot) {
        boolean diff = Objects.equals(userAddress.getUserId(), snapshot.getUserId()) &&
                Objects.equals(userAddress.getName(), snapshot.getName()) &&
                Objects.equals(userAddress.getInterCode(), snapshot.getInterCode()) &&
                Objects.equals(userAddress.getLatitude(), snapshot.getLatitude()) &&
                Objects.equals(userAddress.getLongitude(), snapshot.getLongitude()) &&
                Objects.equals(userAddress.getInternational(), snapshot.getInternational()) &&
                Objects.equals(userAddress.getStructType(), snapshot.getStructType()) &&
                Objects.equals(userAddress.getAddressLocationEncrypt(), snapshot.getAddressLocationEncrypt()) &&
                Objects.equals(userAddress.getBuildingNumberEncrypt(), snapshot.getBuildingNumberEncrypt()) &&
                Objects.equals(userAddress.getUnitNumberEncrypt(), snapshot.getUnitNumberEncrypt()) &&
                Objects.equals(userAddress.getAddressDetail(), snapshot.getAddressDetail()) &&
                Objects.equals(userAddress.getPhoneEncrypt(), snapshot.getPhoneEncrypt());
        if (!diff) {
            return false;
        }
        String extra1 = userAddress.getExtra();
        String extra2 = snapshot.getExtra();
        Map<String, Object> extraMap1 = Jsons.readFromString(extra1);
        Map<String, Object> extraMap2 = Jsons.readFromString(extra2);
        for (String key : extraMap1.keySet()) {
            // 快照表保时洁送审结果更新数据(主要是imgs字段数据) 和 通过snapshotCode读取快照表数据并更新缓存 两个功能有并发问题
            // 因为C订单读snapshotCode得到的快照表数据目前只用了5个敏感字段，imgs可以暂时不对比，后续看情况是否要完全解决并发问题
            if (Objects.equals(key, CommonConstant.IMGS)) {
                continue;
            }
            Object value1 = extraMap1.get(key);
            Object value2 = extraMap2.get(key);
            if (!Objects.equals(value1, value2)) {
                return false;
            }
        }
        return true;
    }
}
