package com.sankuai.sailortrade.address.server.dao;

import com.dianping.cat.Cat;
import com.dianping.zebra.group.router.ZebraForceMasterHelper;
import com.meituan.service.mobile.mtthrift.util.ClientInfoUtil;
import com.sankuai.sailortrade.address.client.user.response.snapshot.SnapshotDto;
import com.sankuai.sailortrade.address.dao.domain.*;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressSnapshotMapper;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;

import com.sankuai.sailortrade.address.server.converter.UserAddressSnapshotConvert;
import com.sankuai.sailortrade.address.server.enums.AddressOperateType;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.enums.TokenPlainType;
import com.sankuai.sailortrade.address.server.mcc.GraySwitchConfig;
import com.sankuai.sailortrade.address.server.remote.TokenRemoteService;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import deps.redis.clients.util.CollectionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Slf4j
@Repository
public class UserAddressSnapshotDao {

    @Resource
    UserAddressSnapshotMapper userAddressSnapshotMapper;

    @Resource
    private UserAddressDao userAddressDao;

    @Resource
    private TokenRemoteService tokenRemoteService;

    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;

    @Autowired
    private UserAddressSnapshotConvert userAddressSnapshotConvert;

    public UserAddressSnapshot selectBySnapshotCode(String addressSnapshotCode) {
        return userAddressSnapshotMapper.selectBySnapshotCode(addressSnapshotCode);
    }

    public List<UserAddressSnapshot> selectBySnapshotCodes(List<String> addressSnapshotCodes) {
        if (CollectionUtils.isEmpty(addressSnapshotCodes)) {
            return Collections.emptyList();
        }
        Boolean masterSwitch = LionKeyEnum.USER_ADDRESS_SNAPSHOT_QUERY_FROM_MASTER_SWITCH.getBooleanValue();
        String clientAppkey = ClientInfoUtil.getClientAppKey();
        try {
            if (Objects.nonNull(masterSwitch) && masterSwitch) {
                if (Objects.equals(clientAppkey, "com.sankuai.sailortrade.tradeapi.server") ) {
                    ZebraForceMasterHelper.forceMasterInLocalContext();
                    log.info("force query userAddress snapshot from master, addressSnapshotCodes:{}", addressSnapshotCodes);
                    CatUtils.logCount("force_query_user_address_snapshot_from_master",1);
                }
            }
            return userAddressSnapshotMapper.selectBySnapshotCodes(addressSnapshotCodes);
        } finally {
            ZebraForceMasterHelper.clearLocalContext();
        }
    }

    @Transactional
    public void saveAddressWithSnapshot(int operateType, UserAddress userAddress, UserAddress userAddressInDB) {
        //operateType 1 新增 2 更新
        if (operateType == AddressOperateType.SAVE.getOperateType() && userAddressInDB == null) {

            long now = Instant.now().toEpochMilli();
            userAddress.setLastUseTime(0L);
            userAddress.setCtime(now);
            userAddress.setUtime(now);
            userAddress.setValid(true);
            userAddressDao.insert(userAddress);

        } else if (operateType == AddressOperateType.UPDATE.getOperateType() || userAddressInDB != null) {
            if (userAddressInDB == null) {
                throw new IllegalArgumentException("");
            }
            userAddress.setUtime(Instant.now().toEpochMilli());
            userAddressDao.updateById(userAddress);
        }
        UserAddress latestUserAddress = userAddressDao.getById(userAddress.getId());
        // 写快照
        addAddressSnapshot(latestUserAddress);
        // 写tokenService
        if (GraySwitchConfig.USER_ADDRESS_SNAPSHOT_TO_TS_GRAY_SWITCH.canShowNewBizEntryByThousand(userAddress.getUserId())) {
            sync2TokenService(latestUserAddress);
        }
    }

    @Transactional
    public void saveAddressWithSnapshotV2(int operateType, UserAddress userAddressPo) {
        //operateType 1 新增 2 更新
        if (operateType == AddressOperateType.SAVE.getOperateType() && userAddressPo.getId() == null) {
            long now = Instant.now().toEpochMilli();
            userAddressPo.setLastUseTime(0L);
            userAddressPo.setCtime(now);
            userAddressPo.setUtime(now);
            userAddressPo.setValid(true);
            userAddressDao.insertV2(userAddressPo);

        } else if (operateType == AddressOperateType.UPDATE.getOperateType()) {
            userAddressPo.setUtime(Instant.now().toEpochMilli());
            userAddressDao.updateByIdV2(userAddressPo);
        }
        // 写快照
        addAddressSnapshot(userAddressPo);
        // 写tokenService
        if (GraySwitchConfig.USER_ADDRESS_SNAPSHOT_TO_TS_GRAY_SWITCH.canShowNewBizEntryByThousand(userAddressPo.getUserId())) {
            sync2TokenService(userAddressPo);
        }
    }

    public void addAddressSnapshot(UserAddress latestUserAddress) {
        // 确保对于字段加密、脱敏处理
        UserAddressSnapshot addressSnapshot = buildAddressSnapshot(latestUserAddress);
        userAddressSnapshotMapper.insertSelective(addressSnapshot);
    }

    private UserAddressSnapshot buildAddressSnapshot(UserAddress latestUserAddress) {
        UserAddressSnapshot addressSnapshot = new UserAddressSnapshot();
        addressSnapshot.setAddressSnapshotCode(latestUserAddress.getAddressSnapshotCode());
        addressSnapshot.setAddressId(latestUserAddress.getId());
        addressSnapshot.setUserId(latestUserAddress.getUserId());
        addressSnapshot.setName(latestUserAddress.getName());
        addressSnapshot.setGenderId(latestUserAddress.getGenderId());
        addressSnapshot.setInterCode(latestUserAddress.getInterCode());
        addressSnapshot.setAddressName(latestUserAddress.getAddressName());
        addressSnapshot.setHouseNumber(latestUserAddress.getHouseNumber());
        addressSnapshot.setLatitude(latestUserAddress.getLatitude());
        addressSnapshot.setLongitude(latestUserAddress.getLongitude());
        addressSnapshot.setAddressSource(latestUserAddress.getAddressSource());
        addressSnapshot.setAdminList(latestUserAddress.getAdminList());
        addressSnapshot.setInternational(latestUserAddress.getInternational());
        addressSnapshot.setExtra(latestUserAddress.getExtra());
        addressSnapshot.setStructType(latestUserAddress.getStructType());
        addressSnapshot.setAddressLocationEncrypt(latestUserAddress.getAddressLocationEncrypt());
        addressSnapshot.setBuildingNumberEncrypt(latestUserAddress.getBuildingNumberEncrypt());
        addressSnapshot.setUnitNumberEncrypt(latestUserAddress.getUnitNumberEncrypt());
        addressSnapshot.setPhoneEncrypt(latestUserAddress.getPhoneEncrypt());
        addressSnapshot.setAddressDetail(latestUserAddress.getAddressDetail());
        addressSnapshot.setBizLine(latestUserAddress.getBizLine());
        addressSnapshot.setCustomerType(latestUserAddress.getCustomerType());
        addressSnapshot.setRegion(latestUserAddress.getRegion());
        addressSnapshot.setDetailsV2Encrypt(latestUserAddress.getDetailsV2Encrypt());
        long ctime = System.currentTimeMillis();
        addressSnapshot.setCtime(ctime);
        addressSnapshot.setUtime(ctime);
        addressSnapshot.setValid(true);
        return addressSnapshot;
    }

    public void updateExtraById(Long id, String updateExtra) {
        userAddressSnapshotMapper.updateExtraById(id, updateExtra, System.currentTimeMillis());
    }

    private void sync2TokenService(UserAddress latestUserAddress) {
        try {
            SnapshotDto dto = userAddressSnapshotConvert.trans2SnapshotDto(latestUserAddress);

            String token = latestUserAddress.getAddressSnapshotCode();
            String data = Jsons.writeToString(dto);


            boolean result = tokenRemoteService.sendData(token, data, TokenPlainType.ADDRESS, false);
            Cat.logEvent("tokenService.send", result ? "success" : "fail");

            String savedData = tokenRemoteService.fetchData(token, TokenPlainType.ADDRESS);
            Cat.logEvent("tokenService.sendThenFetch", Objects.equals(data, savedData) ? "equal" : "notEqual");
        } catch (Exception e) {
            log.error("sync2TokenService error, userAddress.id:{}", latestUserAddress.getId(), e);
        }
    }

    /**
     * 批量查询用户地址快照
     */
    public List<UserAddressSnapshot> batchQueryByIds(List<Long> addressIds) {
        if (CollectionUtils.isEmpty(addressIds)) {
            return Collections.emptyList();
        }
        UserAddressSnapshotExample example = new UserAddressSnapshotExample();
        example.createCriteria().andAddressIdIn(addressIds);
        return userAddressSnapshotMapper.selectByExample(example);
    }
}
