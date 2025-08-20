package com.sankuai.sailortrade.address.server.task.once;

import cn.hutool.core.util.StrUtil;
import com.cip.crane.client.spring.annotation.Crane;
import com.dianping.cat.Cat;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.task.once.param.BadUserNameParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class BadUserNameModify {
    @Autowired
    private UserAddressMapper userAddressMapper;
    @Resource
    private ConfigClient configClient;
    @Autowired
    private ObjectMapper objectMapper;

    @Crane("bad_user_address_flush") //Crane入参必须有,传{}即为空json
    public void executeBadUserNameFlush(String jsonString) throws JsonProcessingException {
        Map<String, Object> paramMap = objectMapper.readValue(jsonString, new TypeReference<Map<String, Object>>() {
        });
        if (paramMap == null || paramMap.isEmpty()) {
            jsonString = configClient.badUserNameParam;
        }

        updateUserData(jsonString);
    }
    public void updateUserData(String jsonString) {
        if (!configClient.openUpdateMethod) {
            log.error("bad_user_address_flush is closed");
            return;
        }
        int successCount = 0;
        int failCount = 0;
        int rejectCount = 0;
        try {
            BadUserNameParam paramList = objectMapper.readValue(jsonString, BadUserNameParam.class);
            if (paramList == null || paramList.getItems() == null || paramList.getItems().isEmpty()) {
                log.warn("ParamList is null or empty, no data to process");
                return;
            }
            for (BadUserNameParam.ParamItem param : paramList.getItems()) {
                if (param == null || param.getId() == null || param.getUserId() == null || param.getBeforeName() == null || param.getAfterName() == null) {
                    log.warn("Invalid param item: {}", param);
                    failCount++;
                    continue;
                }
                Long addressId = param.getId();
                Long userId = param.getUserId();
                String beforeName = param.getBeforeName();
                String afterName = param.getAfterName();
                UserAddress existingAddress = userAddressMapper.selectByPrimaryKey(addressId);
                if (existingAddress != null && existingAddress.getUserId().equals(userId) && existingAddress.getName().equals(beforeName) && existingAddress.getValid().equals(true)) {// 更新用户地址信息
                    // 更新用户地址信息
                    existingAddress.setName(afterName);
                    existingAddress.setUtime(System.currentTimeMillis());
                    // 使用 updateByPrimaryKey 方法更新地址，返回值等于1才视为成功
                    int updateResult = userAddressMapper.updateByPrimaryKeySelective(existingAddress);
                    if (updateResult == 1) {
                        successCount++;
                        logMetric("success");
                        log.info("Successfully updated address for user: {}", userId);
                    } else {
                        failCount++;
                        logMetric("update_failed");
                        log.error("Failed to update address for user: {}. Update result: {}", userId, updateResult);
                    }
                } else {
                    rejectCount++;
                    logMetric("reject");
                    log.error("数据不一致 or 不是有效地址: addressId={}, userId={}, beforeName={}, afterName={}, existingAddress={}", addressId, userId, beforeName, afterName, existingAddress);
                }
            }
        } catch (Exception e) {
            log.error("Error processing input", e);
            Cat.logError(e);
        } finally {
            //执行结束统计成功失败条数
            log.info("Update completed. Success: {}, Fail: {}, Reject: {}", successCount, failCount, rejectCount);
            Cat.logMetricForCount("batch_update_user_name_success", successCount);
            Cat.logMetricForCount("batch_update_user_name_fail", failCount);
            Cat.logMetricForCount("batch_update_user_name_reject", rejectCount);
        }
    }

    private void logMetric(String status) {
        Map<String, String> tags = new HashMap<>();
        tags.put("update_status", status);
        Cat.logMetricForCount("batch_update_user_name", 1, tags);
    }
}