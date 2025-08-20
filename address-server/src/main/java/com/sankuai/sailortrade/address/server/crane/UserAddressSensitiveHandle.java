package com.sankuai.sailortrade.address.server.crane;

import com.alibaba.fastjson.JSON;
import com.cip.crane.client.spring.annotation.Crane;
import com.dianping.cat.Cat;
import com.dianping.cat.message.Message;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressExample;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.task.once.param.UserAddressReconcileParam;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class UserAddressSensitiveHandle {

    @Resource
    private UserAddressMapper userAddressMapper;
    @Autowired
    private AddressSensitiveKmsConfig addressSensitiveKms;
    @Autowired
    private ConfigClient configClient;

    @Crane("user_address_encrypt_anony_handle")
    public void userAddressEncryptAnonyHandle(SensitiveStockDataHandleParam param) {
        log.info("#UserAddressSensitiveHandle.userAddressEncryptAnonyHandle# begin, param:{}", param);

        if (param.getSyncBySpecificId()) {
            sensitiveDataMigrationByIds(param.getIdList());
            return;
        }

        Integer beginId = param.getBeginId();
        Integer endId = param.getEndId();
        Integer limit = param.getLimit();
        long sleepSeconds = param.getSleepSeconds();
        CatUtils.batchLogEvent("user_address_encrypt_anony_handle", "handle_time", 1, 0);
        while (beginId <= endId) {
            sensitiveDataMigration(beginId, limit);
            beginId += limit;
            try {
                Thread.sleep(sleepSeconds);
            } catch (InterruptedException e) {
                e.printStackTrace();
                log.error("task sensitive_stock_data_handle InterruptedException", e);
            }
        }
        log.info("#UserAddressSensitiveHandle.userAddressEncryptAnonyHandle# end，param:{}", JSON.toJSONString(param));
    }

    public void sensitiveDataMigrationByIds(List<Long> idList) {
        if (!configClient.isEncryptTaskSwitch()) {
            log.info("#UserAddressSensitiveHandle.sensitiveDataMigration# isEncryptTaskSwitch close");
            return;
        }
        if (Objects.isNull(idList) || idList.size() > 200) {
            log.warn("#UserAddressSensitiveHandle.sensitiveDataMigration# 处理个数非法，不能超过200个");
            return;
        }
        UserAddressExample userAddressExample = new UserAddressExample();
        UserAddressExample.Criteria criteria = userAddressExample.createCriteria();
        // 设置addressId的查询范围
        criteria.andIdIn(idList);

        List<UserAddress> addressList = userAddressMapper.selectByExample(userAddressExample);
        if (CollectionUtils.isEmpty(addressList)) {
            log.info("#UserAddressSensitiveHandle.sensitiveDataMigration# 数据为空, idList:{}", idList);
            return;
        }

        //遍历处理
        List<Long> failIdList = new ArrayList<>();
        for (UserAddress address : addressList) {
            boolean flushSuccess = sensitiveDataWriteHandle(address);
            if (!flushSuccess) {
                failIdList.add(address.getId());
            }
        }
        if (CollectionUtils.isNotEmpty(failIdList)) {
            log.warn("#UserAddressSensitiveHandle.sensitiveDataMigration#sensitiveDataMigration failIdList:{}", failIdList);
        }
        CatUtils.batchLogEvent("user_address_encrypt_anony_handle", "flush_success", addressList.size(), failIdList.size());
    }

    public void sensitiveDataMigration(long startId, long num) {
        if (!configClient.isEncryptTaskSwitch()) {
            log.info("#UserAddressSensitiveHandle.sensitiveDataMigration# isEncryptTaskSwitch close");
            return;
        }
        if (num <= 0 || num > 200) {
            log.warn("#UserAddressSensitiveHandle.sensitiveDataMigration# 处理个数非法，不能超过200或者小于等于0，当前num值:" + num);
            return;
        }
        //通过开始id和处理数量，查询订单
        UserAddressExample userAddressExample = new UserAddressExample();
        UserAddressExample.Criteria criteria = userAddressExample.createCriteria();
        // 设置addressId的查询范围
        criteria.andIdGreaterThanOrEqualTo(startId);
        criteria.andIdLessThan(startId + num);

        List<UserAddress> addressList = userAddressMapper.selectByExample(userAddressExample);
        if (CollectionUtils.isEmpty(addressList)) {
            log.info("#UserAddressSensitiveHandle.sensitiveDataMigration# 数据为空, startId:{}, num:{}", startId, num);
            return;
        }
        //遍历处理
        List<Long> failIdList = new ArrayList<>();
        for (UserAddress address : addressList) {
            if (skipFlush(address)) {
                continue;
            }
            boolean flushSuccess = sensitiveDataWriteHandle(address);
            if (!flushSuccess) {
                failIdList.add(address.getId());
            }
        }
        if (CollectionUtils.isNotEmpty(failIdList)) {
            log.warn("#UserAddressSensitiveHandle.sensitiveDataMigration#sensitiveDataMigration failIdList:{}", failIdList);
        }
        CatUtils.batchLogEvent("user_address_encrypt_anony_handle", "flush_success", addressList.size(), failIdList.size());
    }

    private boolean skipFlush(UserAddress address) {
        if (address == null) {
            return true;
        }
        if (configClient.isFlushDiffSkip()) {
            return false;
        }
        // 有addressLocation，但是encrypt没有值，需要刷
        if (StringUtils.isNotBlank(address.getAddressLocation()) && StringUtils.isBlank(address.getAddressLocationEncrypt())) {
            return false;
        }
        return true;
    }

    private boolean sensitiveDataWriteHandle(UserAddress userAddress) {
        if (userAddress == null) {
            log.warn("sensitiveDataWriteHandle userAddress is null");
            return true;
        }

        boolean flushSuccess = true;
        try {
            String addressLocationEncrypt = addressSensitiveKms.encryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, userAddress.getAddressLocation());

            UserAddress update = new UserAddress();
            // encrypt字段
            update.setAddressLocationEncrypt(addressLocationEncrypt);

            update.setUtime(userAddress.getUtime() + 1);
            // 变更条件
            UserAddressExample userAddressExample = new UserAddressExample();
            UserAddressExample.Criteria criteria = userAddressExample.createCriteria();
            criteria.andIdEqualTo(userAddress.getId());
            criteria.andAddressLocationEqualTo(userAddress.getAddressLocation());

            int result = userAddressMapper.updateByExampleSelective(update, userAddressExample);
            if (result <= 0) {
                flushSuccess = false;
            }
        } catch (Exception e) {
            log.warn("#UserAddressSensitiveHandle.sensitiveDataWriteHandle# exception", e);
            flushSuccess = false;
        }
        return flushSuccess;
    }

    @Data
    public static class SensitiveStockDataHandleParam {
        private Integer beginId;
        private Integer endId;
        private Integer limit;
        private long sleepSeconds;

        private Boolean syncBySpecificId = false;
        private List<Long> idList;
    }

    @Crane("address_location_encrypt_reconcile")
    public void addressLocationEncryptReconcile(UserAddressReconcileParam param) throws GeneralSecurityException, InterruptedException {
        Long startId = param.getStartId();
        Long endId = param.getEndId();
        Integer step = param.getStep();

        List<String> failIdList = new ArrayList<>();

        while (startId <= endId) {
            //通过开始id和处理数量，查询订单
            UserAddressExample userAddressExample = new UserAddressExample();
            UserAddressExample.Criteria criteria = userAddressExample.createCriteria();
            // 设置addressId的查询范围
            criteria.andIdGreaterThanOrEqualTo(startId);
            criteria.andIdLessThan(startId + step);

            int failedCount = 0;
            List<UserAddress> addressList = userAddressMapper.selectByExample(userAddressExample);
            for (UserAddress address : addressList) {
                String addressLocation = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.ADDRESS_DETAIL_KEY_NAME, address.getAddressLocationEncrypt());
                if (!StringUtils.equals(addressLocation, address.getAddressLocation())) {
                    log.error("addressLocationEncryptReconcile 不一致, address:{}", address);
                    failedCount ++;
                    failIdList.add(String.valueOf(address.getId()));
                }
            }

            startId += step;
            CatUtils.batchLogEvent("addressLocationEncryptReconcile", "reconcile_success", addressList.size(), failedCount);
            Thread.sleep(param.getSleepTimeSecond());
        }
        if (CollectionUtils.isNotEmpty(failIdList)) {
            log.warn("addressLocationEncryptReconcile failIdList:{}", String.join(",", failIdList));
        }
    }
}
