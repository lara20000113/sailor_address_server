package com.sankuai.sailortrade.address.server.bo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 可动态配置结构化地址
 * 支持不同region的不同结构化地址
 */
@Data
@Slf4j
public class UserAddressDetailsV2 implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 存储所有字段值的Map
     */
    private Map<String, String> fields = new HashMap<>();

    /**
     * 获取指定字段值
     */
    public String getField(String fieldName) {
        return fields.get(fieldName);
    }

    /**
     * 设置指定字段值
     */
    public void setField(String fieldName, String value) {
        fields.put(fieldName, value);
    }

    /**
     * 从JSON字符串解析
     */
    public static UserAddressDetailsV2 fromJson(String json) {
        if (StringUtils.isBlank(json)) {
            return new UserAddressDetailsV2();
        }

        try {
            JSONObject jsonObject = JSON.parseObject(json);
            UserAddressDetailsV2 details = new UserAddressDetailsV2();

            // 将JSON中的所有字段添加到fields中
            for (String key : jsonObject.keySet()) {
                String value = jsonObject.getString(key);
                if (value != null) {
                    details.setField(key, value);
                }
            }

            return details;
        } catch (Exception e) {
            log.error("Failed to parse AddressDetailsV2 from JSON: {}", json, e);
            return new UserAddressDetailsV2();
        }
    }
    /**
     * 从JSON字符串解析数据
     * @param json JSON字符串
     */
    public void parseFromJson(String json) {
        if (StringUtils.isBlank(json)) {
            log.warn("Empty JSON string provided for parsing");
            return;
        }

        try {
            // 解析JSON字符串
            JSONObject jsonObject = JSON.parseObject(json);

            // 清空现有字段
            fields.clear();

            // 遍历JSON对象的所有字段，添加到fields中
            for (String key : jsonObject.keySet()) {
                String value = jsonObject.getString(key);
                if (value != null) {
                    fields.put(key, value);
                }
            }

            log.debug("Successfully parsed UserAddressDetailsV2 from JSON with {} fields", fields.size());
        } catch (Exception e) {
            log.error("Failed to parse UserAddressDetailsV2 from JSON: {}", json, e);
        }
    }


    /**
     * 转换为JSON字符串
     */
    public String toJson() {
        return JSON.toJSONString(fields);
    }

}

