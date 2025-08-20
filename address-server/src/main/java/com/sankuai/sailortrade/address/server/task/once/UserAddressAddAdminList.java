package com.sankuai.sailortrade.address.server.task.once;

import com.cip.crane.client.spring.annotation.Crane;
import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCityView;
import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.dao.mapper.extend.UserAddressExtendMapper;
import com.sankuai.sailortrade.address.dao.mapper.extend.UserAddressSnapshotExtendMapper;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.dao.UserAddressSnapshotDao;
import com.sankuai.sailortrade.address.server.remote.LbsRemoteService;
import com.sankuai.sailortrade.address.server.task.once.param.UserAddressAddAdminListParam;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author : panzm
 * 对存量的地址更新其adminlist字段
 * Created on 2023/6/12
 */
@Component
@Slf4j
public class UserAddressAddAdminList {

    @Resource
    private UserAddressDao userAddressDao;
    @Resource
    private UserAddressSnapshotDao userAddressSnapshotDao;
    @Resource
    private LbsRemoteService lbsRemoteService;
    @Resource
    private UserAddressExtendMapper userAddressExtendMapper;
    @Resource
    private UserAddressSnapshotExtendMapper userAddressSnapshotExtendMapper;

    private final List<Long> errorAddressIds = Collections.synchronizedList(new ArrayList<>());

    @Crane("user_address_and_snapshot_add_admin_list")
    public void addAdminList(UserAddressAddAdminListParam param) {
        try {
            log.info("task user_address_and_snapshot_add_admin_list begin, param:{}", param);

            if (StringUtils.isBlank(param.getFilePath())) {
                log.error("filePath is empty");
                return;
            }

            String filePath = param.getFilePath();
            List<Long> addressIds = readAddressIdsFromFile(filePath);
            log.info("Total address ids from file: {}", addressIds.size());

            List<UserAddress> userAddresses = userAddressDao.batchQueryByIds(addressIds);
            List<UserAddressSnapshot> userAddressSnapshots = userAddressSnapshotDao.batchQueryByIds(addressIds);

            userAddresses.stream()
                    .filter(x -> StringUtils.isBlank(x.getAdminList()))
                    .forEach(x -> x.setAdminList(assembleCityInfo(x.getId(), x.getLatitude(), x.getLongitude())));

            userAddressSnapshots.stream()
                    .filter(y -> StringUtils.isBlank(y.getAdminList()))
                    .forEach(y -> y.setAdminList(assembleCityInfo(y.getAddressId(), y.getLatitude(), y.getLongitude())));

            if (!errorAddressIds.isEmpty()) {
                log.error("Some addresses failed to process, errorAddressIds: {}", errorAddressIds);
                writeErrorIdsToFile(errorAddressIds, param.getErrorFilePath());
            }

            try {
                userAddressExtendMapper.batchUpdateAdminList(userAddresses);
                userAddressSnapshotExtendMapper.batchUpdateAdminList(userAddressSnapshots);
            } catch (Exception e) {
                log.error("Failed to update addresses", e);
                throw e;
            }

            log.info("Successfully updated addresses: {}, snapshots: {}",
                    userAddresses.size(),
                    userAddressSnapshots.size());
        } finally {
            errorAddressIds.clear();
        }
    }

    private List<Long> readAddressIdsFromFile(String filePath) {
        List<Long> addressIds = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    addressIds.add(Long.parseLong(line.trim()));
                } catch (NumberFormatException e) {
                    log.warn("Invalid address id in file: {}", line);
                }
            }
        } catch (IOException e) {
            log.error("Error reading address ids file: {}", filePath, e);
            throw new RuntimeException("Failed to read address ids file: " + filePath, e);
        }
        return addressIds;
    }

    private void writeErrorIdsToFile(List<Long> errorIds, String errorFilePath) {
        if (CollectionUtils.isEmpty(errorIds)) {
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(errorFilePath))) {
            for (Long id : errorIds) {
                writer.write(String.valueOf(id));
                writer.newLine();
            }
            log.info("Error address ids have been written to file: {}", errorFilePath);
        } catch (IOException e) {
            log.error("Failed to write error ids to file: {}", errorFilePath, e);
        }
    }

    private String assembleCityInfo(Long id, String latitude, String longitude) {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            log.error("sleep exception", e);
        }
        SailorCityView sailorCityView = lbsRemoteService.queryCityInfo(latitude, longitude);
        if (sailorCityView == null) {
            log.error("queryCityInfo return null, userAddressId:{}", id);
            errorAddressIds.add(id);
            return "";
        }
        List<AddressAdmin> addressAdminList = new ArrayList<>();
        boolean hasMissingFields = false;

        if (!addAddressAdmin(addressAdminList, sailorCityView.getProvinceId(), 1, latitude, longitude, "Province ID")) {
            hasMissingFields = true;
        }
        if (!addAddressAdmin(addressAdminList, sailorCityView.getCityId(), 2, latitude, longitude, "City ID")) {
            hasMissingFields = true;
        }
        if (!addAddressAdmin(addressAdminList, sailorCityView.getDistrictId(), 3, latitude, longitude, "District ID")) {
            hasMissingFields = true;
        }
        if (!hasMissingFields && !addressAdminList.isEmpty()) {
            return Jsons.writeToString(addressAdminList);
        } else {
            errorAddressIds.add(id);
            log.error("AddressAdminList has missing fields or is empty, userAddressId:{}", id);
        }
        return "";
    }

    private boolean addAddressAdmin(List<AddressAdmin> addressAdminList, Long name, int level, String latitude, String longitude, String idType) {
        if (name == null) {
            log.error("{} is null for latitude: {}, longitude: {}", idType, latitude, longitude);
            return false;
        } else {
            AddressAdmin admin = new AddressAdmin();
            admin.setName(String.valueOf(name));
            admin.setLevel(level);
            addressAdminList.add(admin);
            return true;
        }
    }
}