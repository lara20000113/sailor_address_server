package com.sankuai.sailortrade.address.server.task.once;

import com.cip.crane.client.spring.annotation.Crane;
import com.dianping.cat.Cat;
import com.dianping.zebra.group.router.ZebraForceMasterHelper;
import com.google.common.util.concurrent.RateLimiter;
import com.meituan.xframe.boot.zebra.autoconfigure.router.annotation.ZebraForceMaster;
import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.sailortrade.address.client.user.response.snapshot.SnapshotDto;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshotExample;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressSnapshotMapper;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.converter.UserAddressSnapshotConvert;
import com.sankuai.sailortrade.address.server.enums.TokenPlainType;
import com.sankuai.sailortrade.address.server.remote.TokenRemoteService;
import com.sankuai.sailortrade.address.server.task.once.param.SnapshotSync2TokenServiceParam;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class SnapshotSync2TokenService {
    @Resource
    private UserAddressSnapshotMapper userAddressSnapshotMapper;

    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;

    @Autowired
    private TokenRemoteService tokenRemoteService;

    @Autowired
    private UserAddressSnapshotConvert userAddressSnapshotConvert;

    private RateLimiter processRateLimiter;

    @ConfigValue(key = "fix_token_service_address_data_rate_limit", defaultValue = "10")
    private Integer RATE_LIMIT;


    @PostConstruct
    public void init() {
        processRateLimiter = RateLimiter.create(RATE_LIMIT);
    }

    @Crane("fix_token_service_address_data")
    public void fixTokenServiceAddressData(SnapshotSync2TokenServiceParam param) throws GeneralSecurityException {
        if (param == null) {
            log.warn("Param is null, skipping data fix.");
            return;
        }
        processRateLimiter.setRate(RATE_LIMIT);
        if (param.getByTimeRange()) {
            fixDataByTimeRange(param);
        } else {
            fixDataBySnapshotCodes(param);
        }
    }

    private void fixDataByTimeRange(SnapshotSync2TokenServiceParam param) throws GeneralSecurityException {
        if (StringUtils.isBlank(param.getStartTime()) || StringUtils.isBlank(param.getEndTime())) {
            log.warn("Start time or end time is blank, cannot fix data by time range.");
            return;
        }

        LocalDateTime startTime = parseDateTime(param.getStartTime());
        LocalDateTime endTime = parseDateTime(param.getEndTime());

        if (startTime.isAfter(endTime)) {
            log.warn("Start time is after end time, invalid time range.");
            return;
        }

        UserAddressSnapshotExample example = new UserAddressSnapshotExample();
        example.createCriteria()
                .andUtimeBetween(startTime.toInstant(ZoneOffset.of("+8")).toEpochMilli(),
                        endTime.toInstant(ZoneOffset.of("+8")).toEpochMilli());

        processSnapshots(userAddressSnapshotMapper.selectByExample(example));
    }

    private void fixDataBySnapshotCodes(SnapshotSync2TokenServiceParam param) throws GeneralSecurityException {
        List<String> snapshotCodes = param.getSnapshotCodes();
        if (CollectionUtils.isEmpty(snapshotCodes)) {
            log.warn("Snapshot codes are empty, cannot fix data by snapshot codes.");
            return;
        }
        ZebraForceMasterHelper.forceMasterInLocalContext();
        processSnapshots(userAddressSnapshotMapper.selectBySnapshotCodes(snapshotCodes));
    }

    private void processSnapshots(List<UserAddressSnapshot> userAddressSnapshots) throws GeneralSecurityException {
        if (CollectionUtils.isEmpty(userAddressSnapshots)) {
            log.info("No user address snapshots found for processing.");
            return;
        }

        for (UserAddressSnapshot snapshot : userAddressSnapshots) {
            if (snapshot == null) continue;

            processRateLimiter.acquire();

            SnapshotDto dto = userAddressSnapshotConvert.trans2SnapshotDto(snapshot);
            String token = snapshot.getAddressSnapshotCode();
            String data = Jsons.writeToString(dto);


            boolean result = tokenRemoteService.sendData(token, data, TokenPlainType.ADDRESS, true);
            Cat.logEvent("tokenService.send.force", result ? "success" : "fail");

            String savedData = tokenRemoteService.fetchData(token, TokenPlainType.ADDRESS);
            Cat.logEvent("tokenService.sendThenFetch.force", Objects.equals(data, savedData) ? "equal" : "notEqual");
        }
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
