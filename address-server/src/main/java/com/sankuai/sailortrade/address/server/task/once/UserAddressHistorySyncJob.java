package com.sankuai.sailortrade.address.server.task.once;

import com.cip.crane.client.spring.annotation.Crane;
import com.dianping.cat.Cat;
import com.dianping.cat.message.Message;
import com.google.common.util.concurrent.RateLimiter;
import com.meituan.kafka.javaclient.common.metrics.stats.Rate;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressExample;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshotExample;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressSnapshotMapper;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.service.UserAddressCommonService;
import com.sankuai.sailortrade.address.server.task.once.param.SnapshotSync2TokenServiceParam;
import com.sankuai.sailortrade.address.server.task.once.param.UserAddressHistorySyncParam;
import com.sankuai.sailortrade.address.server.task.once.param.UserAddressReconcileParam;
import com.sankuai.sailortrade.address.server.utils.IdGeneratorHelper;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Component
public class UserAddressHistorySyncJob {
    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private UserAddressSnapshotMapper userAddressSnapshotMapper;

    @Autowired
    private IdGeneratorHelper idGeneratorHelper;

    @Autowired
    private SnapshotSync2TokenService snapshotSync2TokenService;

    @Autowired
    private UserAddressCommonService userAddressCommonService;

    @ConfigValue(key = "user_address_to_snapshot_batch_max_count", defaultValue = "100000")
    private Integer MAX_COUNT;

    @ConfigValue(key = "user_address_to_snapshot_rate_limit", defaultValue = "10")
    private Integer RATE_LIMIT;

    private RateLimiter fetchRateLimiter;
    private RateLimiter processRateLimiter;

    private RateLimiter readLimiter;

    @PostConstruct
    public void init() {
        fetchRateLimiter = RateLimiter.create(RATE_LIMIT);
        processRateLimiter = RateLimiter.create(RATE_LIMIT);
        readLimiter = RateLimiter.create(RATE_LIMIT);
    }

    // 同步地址库表数据到快照表，并回写地址库表
    @Crane("sync_history_to_snapshot")
    public void syncHistoryToSnapshot(UserAddressHistorySyncParam param) throws TException {
        log.info("Starting syncHistoryToSnapshot with param: {}", Jsons.writeToString(param));

        fetchRateLimiter.setRate(RATE_LIMIT);
        processRateLimiter.setRate(RATE_LIMIT);

        if (param.getSyncBySpecificId()) {
            processDataByIds(param);
        } else {
            validateDataCount(param.getStartId(), param.getEndId());
            processDataInBatches(param);
        }
    }

    private void validateDataCount(Long startId, Long endId) {
        UserAddressExample example = new UserAddressExample();
        example.createCriteria()
                .andIdGreaterThanOrEqualTo(startId)
                .andIdLessThan(endId)
                .andAddressSnapshotCodeEqualTo("")
                .andValidEqualTo(true);

        Long count = userAddressMapper.countByExample(example);
        if (count > MAX_COUNT) {
            String errorMessage = "Too many records to sync, count: " + count;
            log.error(errorMessage);
            throw new RuntimeException(errorMessage);
        }
        log.info("Data count validation successful, count: {}", count);
    }

    private void processDataByIds(UserAddressHistorySyncParam param) throws TException {
        List<Long> idList = param.getIdList();
        if (CollectionUtils.isEmpty(idList)) {
            return;
        }
        UserAddressExample example = new UserAddressExample();
        example.createCriteria().andIdIn(idList).andValidEqualTo(true);
        List<UserAddress> userAddressList = userAddressMapper.selectByExample(example);
        processUserAddresses(userAddressList);
    }

    private void processDataInBatches(UserAddressHistorySyncParam param) throws TException {
        Long currentId = param.getStartId();
        Integer step = param.getStep();

        while (currentId < param.getEndId()) {
            List<UserAddress> userAddressList = fetchUserAddresses(currentId, step);
            log.info("Fetched user addresses, currentId: {}, step: {}, size: {}", currentId, step, userAddressList.size());

            if (CollectionUtils.isNotEmpty(userAddressList)) {
                processUserAddresses(userAddressList);
            }
            currentId = getNextStartId(currentId, step, userAddressList);
        }
    }

    // 每次处理id在[currentId, currentId+step)范围内的数据
    // 该范围内的数据条目数可能每次都不一样，甚至可能为空，不过避免了order by ... limit ...的复杂操作
    private List<UserAddress> fetchUserAddresses(Long currentId, Integer step) {
        fetchRateLimiter.acquire();
        UserAddressExample example = new UserAddressExample();
        example.createCriteria()
                .andIdGreaterThanOrEqualTo(currentId)
                .andIdLessThan(currentId + step)
                .andAddressSnapshotCodeEqualTo("")
                .andValidEqualTo(true);
        return userAddressMapper.selectByExample(example);
    }

    private void processUserAddresses(List<UserAddress> userAddressList) throws TException {
        for (UserAddress userAddress : userAddressList) {
            processRateLimiter.acquire();
            List<UserAddressSnapshot> existingSnapshots = queryExistingSnapshot(userAddress);
            handleSnapshotPersistence(userAddress, existingSnapshots);
        }
    }

    private void handleSnapshotPersistence(UserAddress userAddress, List<UserAddressSnapshot> existingSnapshots) throws TException {
        if (CollectionUtils.isEmpty(existingSnapshots)) {
            Cat.logEvent("syncHistoryToSnapshot.queryExistingSnapshot", "empty");
            UserAddressSnapshot snapshot = createSnapshotFromAddress(userAddress);
            if (syncToSnapshot(snapshot)) {
                Cat.logEvent("syncHistoryToSnapshot.syncToSnapshot", "true");
            } else {
                logAndContinue("syncHistoryToSnapshot.syncToSnapshot", "false",
                        "Failed to sync to snapshot", userAddress);
                return;
            }
            if (updateUserAddressWithSnapshot(snapshot)) {
                Cat.logEvent("syncHistoryToSnapshot.updateUserAddressWithSnapshot", "true");
            } else {
                logAndContinue("syncHistoryToSnapshot.updateUserAddressWithSnapshot", "false",
                        "Failed to update user address with snapshot", userAddress);
            }
        } else if (existingSnapshots.size() == 1) {
            Cat.logEvent("syncHistoryToSnapshot.queryExistingSnapshot", "exactlyOne");
            if (updateUserAddressWithSnapshot(existingSnapshots.get(0))) {
                Cat.logEvent("syncHistoryToSnapshot.updateUserAddressWithSnapshot", "true");
            } else {
                logAndContinue("syncHistoryToSnapshot.updateUserAddressWithSnapshot", "false",
                        "Failed to update user address with snapshot", userAddress);
            }
        } else {
            log.error("More than one snapshot found for userAddress: {}", Jsons.writeToString(userAddress));
            Cat.logEvent("syncHistoryToSnapshot.queryExistingSnapshot", "moreThanOne",
                    Message.SUCCESS, "userAddress=" + Jsons.writeToString(userAddress));
        }
    }

    private void logAndContinue(String eventName, String status, String errorMessage, UserAddress userAddress) {
        Cat.logEvent(eventName, status);
        log.error("{} for userAddress: {}", errorMessage, Jsons.writeToString(userAddress));
    }

    private List<UserAddressSnapshot> queryExistingSnapshot(UserAddress userAddress) {
        UserAddressSnapshotExample example = new UserAddressSnapshotExample();
        example.createCriteria()
                .andAddressIdEqualTo(userAddress.getId())
                .andUserIdEqualTo(userAddress.getUserId())
                .andNameEqualTo(userAddress.getName())
                .andGenderIdEqualTo(userAddress.getGenderId())
                .andInterCodeEqualTo(userAddress.getInterCode())
                .andAddressNameEqualTo(userAddress.getAddressName())
                .andHouseNumberEqualTo(userAddress.getHouseNumber())
                .andLatitudeEqualTo(userAddress.getLatitude())
                .andLongitudeEqualTo(userAddress.getLongitude())
                .andAddressSourceEqualTo(userAddress.getAddressSource())
                .andAdminListEqualTo(userAddress.getAdminList())
                .andInternationalEqualTo(userAddress.getInternational())
                .andStructTypeEqualTo(userAddress.getStructType())
                .andAddressLocationEncryptEqualTo(userAddress.getAddressLocationEncrypt())
                .andBuildingNumberEncryptEqualTo(userAddress.getBuildingNumberEncrypt())
                .andUnitNumberEncryptEqualTo(userAddress.getUnitNumberEncrypt())
                .andPhoneEncryptEqualTo(userAddress.getPhoneEncrypt())
                .andAddressDetailEqualTo(userAddress.getAddressDetail())
                .andValidEqualTo(true);

        List<UserAddressSnapshot> snapshots = userAddressSnapshotMapper.selectByExample(example);
        log.info("Queried existing snapshots: {}", Jsons.writeToString(snapshots));

        return filterSnapshotsByExtra(userAddress, snapshots);
    }

    private List<UserAddressSnapshot> filterSnapshotsByExtra(UserAddress userAddress, List<UserAddressSnapshot> snapshots) {
        return snapshots.stream()
                .filter(snapshot -> {
                    Map<String, Object> extraMap1 = Jsons.readFromString(userAddress.getExtra());
                    Map<String, Object> extraMap2 = Jsons.readFromString(snapshot.getExtra());
                    return extraMap1.keySet().stream().allMatch(key -> Objects.equals(extraMap1.get(key), extraMap2.get(key)));
                })
                .collect(Collectors.toList());
    }

    private UserAddressSnapshot createSnapshotFromAddress(UserAddress userAddress) throws TException {
        UserAddressSnapshot snapshot = new UserAddressSnapshot();
        snapshot.setAddressSnapshotCode(idGeneratorHelper.generateId());
        snapshot.setAddressId(userAddress.getId());
        snapshot.setUserId(userAddress.getUserId());
        snapshot.setName(userAddress.getName());
        snapshot.setGenderId(userAddress.getGenderId());
        snapshot.setInterCode(userAddress.getInterCode());
        snapshot.setAddressName(userAddress.getAddressName());
        snapshot.setHouseNumber(userAddress.getHouseNumber());
        snapshot.setLatitude(userAddress.getLatitude());
        snapshot.setLongitude(userAddress.getLongitude());
        snapshot.setAddressSource(userAddress.getAddressSource());
        snapshot.setAdminList(userAddress.getAdminList());
        snapshot.setInternational(userAddress.getInternational());
        snapshot.setExtra(userAddress.getExtra());
        snapshot.setStructType(userAddress.getStructType());
        snapshot.setAddressLocationEncrypt(userAddress.getAddressLocationEncrypt());
        snapshot.setBuildingNumberEncrypt(userAddress.getBuildingNumberEncrypt());
        snapshot.setUnitNumberEncrypt(userAddress.getUnitNumberEncrypt());
        snapshot.setPhoneEncrypt(userAddress.getPhoneEncrypt());
        snapshot.setAddressDetail(userAddress.getAddressDetail());
        snapshot.setCtime(Instant.now().toEpochMilli());
        snapshot.setUtime(Instant.now().toEpochMilli());
        snapshot.setValid(true);

        log.info("Generated snapshot from address: {}", Jsons.writeToString(snapshot));
        return snapshot;
    }

    private boolean syncToSnapshot(UserAddressSnapshot snapshot) {
        boolean success = userAddressSnapshotMapper.insertSelective(snapshot) > 0;
        log.info("Sync to snapshot {}: {}", success ? "succeeded" : "failed", Jsons.writeToString(snapshot));
        return success;
    }

    private boolean updateUserAddressWithSnapshot(UserAddressSnapshot snapshot) {
        UserAddress userAddress = new UserAddress();
        userAddress.setId(snapshot.getAddressId());
        userAddress.setAddressSnapshotCode(snapshot.getAddressSnapshotCode());

        boolean success = userAddressMapper.updateAddressSnapshot(userAddress) > 0;
        if (!success) {
            log.error("Failed to update user address with snapshot: {}", Jsons.writeToString(snapshot));
        }

        try {
            SnapshotSync2TokenServiceParam param = new SnapshotSync2TokenServiceParam();
            param.setSnapshotCodes(Collections.singletonList(snapshot.getAddressSnapshotCode()));
            snapshotSync2TokenService.fixTokenServiceAddressData(param);
        } catch (GeneralSecurityException e) {
            log.error("syncDAddressHistoryToSnapshot failed to send data to token service", e);
        }

        return success;
    }

    private Long getNextStartId(Long currentId, Integer step, List<UserAddress> userAddressList) {
        return CollectionUtils.isEmpty(userAddressList)
                ? currentId + step
                : userAddressList.stream()
                .mapToLong(UserAddress::getId)
                .max()
                .orElse(currentId) + 1;
    }

    @Crane("address_snapshot_reconcile")
    public void addressSnapshotReconcile(UserAddressReconcileParam param) {
        log.info("addressSnapshotReconcile start, param: {}", Jsons.writeToString(param));
        Long startId = param.getStartId();
        Long endId = param.getEndId();
        Long qps = param.getReadQps();
        readLimiter.setRate(qps);

        List<String> failIdList = new ArrayList<>();

        for (long addressId = startId; addressId < endId; addressId++) {
            readLimiter.acquire();
            boolean bcpCompareSucc = userAddressCommonService.snapshotBcpDiff(addressId);
            if (!bcpCompareSucc) {
                failIdList.add(String.valueOf(addressId));
            }
        }

        if (CollectionUtils.isNotEmpty(failIdList)) {
            log.error("addressSnapshotReconcile failIdList: {}", String.join(",", failIdList),
                    new BizException("addressSnapshotReconcileFailed"));
        }

        log.info("addressSnapshotReconcile end");
    }

}
