package com.sankuai.sailortrade.address.server.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sankuai.sailortrade.address.client.base.TRespCodeEnum;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSchema;
import com.sankuai.sailortrade.address.client.user.response.GetUserAddressSchemaResponse;
import com.sankuai.sailortrade.address.server.bo.UserAddressDetailsV2;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.dao.UserAddressSchemaDao;
import com.sankuai.sailortrade.address.server.exception.BizException;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.service.UserAddressSchemaService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.sankuai.sailortrade.address.server.constant.UserAddressSchemaConstant.COMBINED_ADDRESS_BRIEF_TEMPLATE;

@Service
@Slf4j
public class UserAddressSchemaServiceImpl implements UserAddressSchemaService {
    // 定义静态正则表达式模式
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{([^{}]+)\\}");
    @Autowired
    private UserAddressSchemaDao userAddressSchemaDao;

    @Resource
    private ConfigClient configClient;

    @Override
    public GetUserAddressSchemaResponse getAllUserAddressSchema()  throws BizException{
        GetUserAddressSchemaResponse response = new GetUserAddressSchemaResponse();
        try {
            List<UserAddressSchema> allSchemasInDB = userAddressSchemaDao.getAllValidSchemas();
            JSONObject allSchemasJson = new JSONObject();
            for (UserAddressSchema userAddressSchema : allSchemasInDB) {
                if (userAddressSchema.getRegion() != null && userAddressSchema.getSchemaJson() != null) {
                    try {
                        JSONObject schemaJson = JSON.parseObject(userAddressSchema.getSchemaJson());
                        allSchemasJson.put(userAddressSchema.getRegion(), schemaJson);
                    } catch (Exception e) {
                        log.error("Failed to parse schema for region {}: {}", userAddressSchema.getRegion(), e.getMessage());
                    }
                }
            }
            response.setSchemaJson(allSchemasJson.toJSONString());
            return response;
        } catch (Exception e) {
            log.error("Failed to get all user address schemas", e);
            throw BizException.of(TRespCodeEnum.PROCESS_FAIL, I18nClientHolder.basicClient.getText(TRespCodeEnum.PROCESS_FAIL.getMsgI18nKey()));
        }
    }

    @Override
    public String getUserAddressSchemaByRegion(String region) {
        if (StringUtils.isBlank(region)) {
            log.warn("getUserAddressSchemaByRegion called with blank region");
            return "{}";
        }

        try {
            List<UserAddressSchema> schemaOfOneRegion = userAddressSchemaDao.getByRegion(region);
            if (CollectionUtils.isEmpty(schemaOfOneRegion)) {
                log.warn("No schema found for region: {}", region);
                return "{}";
            }
            if (schemaOfOneRegion.size() > 1) {
                log.error("getUserAddressSchemaByRegion schemaOfOneRegion size > 1 region:{}", region);
            }

            UserAddressSchema userAddressSchema = schemaOfOneRegion.get(0);
            String schemaContent = userAddressSchema.getSchemaJson();

            if (StringUtils.isBlank(schemaContent)) {
                log.warn("Empty schema content for region: {}", region);
                return "{}";
            }

            try {
                JSONObject schemaJson = JSON.parseObject(schemaContent);
                return schemaJson.toJSONString();
            } catch (Exception e) {
                log.error("Invalid JSON format in schema for region: {}", region, e);
                return "{}";
            }
        } catch (Exception e) {
            log.error("Failed to get user address schemas by region", e);
            return "{}";
        }
    }

    @Override
    public String getUserAddressSchemaByRegionAndStructType(String region, String structTypeStr) {
        if (StringUtils.isBlank(region)) {
            log.warn("Invalid parameters: region={}, addressType={}", region, structTypeStr);
            return "{}";
        }

        try {
            List<UserAddressSchema> schemaOfOneRegion = userAddressSchemaDao.getByRegion(region);
            if (CollectionUtils.isEmpty(schemaOfOneRegion)) {
                log.warn("No schema found for region: {}", region);
                return "{}";
            }
            if (schemaOfOneRegion.size() > 1) {
                log.error("getUserAddressSchemaByRegion schemaOfOneRegion size > 1 region:{}", region);
            }
            UserAddressSchema userAddressSchema = schemaOfOneRegion.get(0);
            String schemaContent = userAddressSchema.getSchemaJson();

            if (StringUtils.isBlank(schemaContent)) {
                log.warn("Empty schema content for region: {}", region);
                return "{}";
            }

            // 解析JSON并获取指定addressType的schema
            try {
                JSONObject schemaJson = JSON.parseObject(schemaContent);

                // 创建结果对象，包含所有需要的信息
                JSONObject resultJson = new JSONObject();

                // 获取地址长文本拼接模板
                String combinedAddressBriefTemplate = schemaJson.getString("combinedAddressBriefTemplate");
                if (StringUtils.isNotBlank(combinedAddressBriefTemplate)) {
                    resultJson.put("combinedAddressBriefTemplate", combinedAddressBriefTemplate);
                }

                // 获取地址详细信息拼接模板
                String combinedAddressDetailTemplate = schemaJson.getString("combinedAddressDetailTemplate");
                if (StringUtils.isNotBlank(combinedAddressDetailTemplate)) {
                    resultJson.put("combinedAddressDetailTemplate", combinedAddressDetailTemplate);
                }

                // 获取byRegionCommand里的fields
                JSONObject byRegionCommand = schemaJson.getJSONObject("byRegionCommand");
                JSONArray byRegionFields = null;
                if (byRegionCommand != null && byRegionCommand.containsKey("fields")) {
                    byRegionFields = byRegionCommand.getJSONArray("fields");
                    if (byRegionFields != null) {
                        resultJson.put("fields", byRegionFields);
                    }
                }

                // 查找addressType对应的schema
                JSONArray addressTypes = schemaJson.getJSONArray("addressType");
                if (addressTypes == null || addressTypes.isEmpty()) {
                    log.info("No addressType found in schema for region: {}", region);
                    return resultJson.isEmpty() ? "{}" : resultJson.toJSONString();
                }

                // 获取addressType里的fields，并合并到resultJson里
                for (int i = 0; i < addressTypes.size(); i++) {
                    JSONObject typeObj = addressTypes.getJSONObject(i);
                    if (typeObj.containsKey(structTypeStr)) {
                        JSONObject typeSchema = typeObj.getJSONObject(structTypeStr);
                        if (typeSchema != null && typeSchema.containsKey("fields")) {
                            JSONArray typeFields = typeSchema.getJSONArray("fields");
                            if (typeFields != null) {
                                // 如果已经有byRegionFields，合并两个数组
                                if (byRegionFields != null) {
                                    // 创建一个新的JSONArray来存储合并后的结果
                                    JSONArray mergedFields = new JSONArray();

                                    // 添加byRegionFields中的所有元素
                                    mergedFields.addAll(byRegionFields);

                                    // 添加typeFields中的所有元素
                                    mergedFields.addAll(typeFields);

                                    resultJson.put("fields", mergedFields);
                                } else {
                                    // 如果没有byRegionFields，直接使用typeFields
                                    resultJson.put("fields", typeFields);
                                }
                            }
                        }
                        break;
                    }
                }

                if (!resultJson.containsKey("fields")) {
                    log.warn("AddressType {} not found in schema for region: {}", structTypeStr, region);
                }

                return resultJson.isEmpty() ? "{}" : resultJson.toJSONString();
            } catch (Exception e) {
                log.error("Failed to parse schema JSON for region: {}, addressType: {}", region, structTypeStr, e);
                return "{}";
            }
        } catch (Exception e) {
            log.error("Failed to get schema for region: {} and addressType: {}", region, structTypeStr, e);
            return "{}";
        }
    }

    // 选择schema模板拼接地址长文本/地址详细信息
    @Override
    public String formatAddress(UserAddressDetailsV2 detailsV2, String region, String structTypeStr, String templateName, String extra) {
        if (detailsV2 == null || StringUtils.isBlank(region)) {
            log.warn("Invalid parameters for formatAddress");
            return "";
        }

        String schemaOfOneStructType = getUserAddressSchemaByRegionAndStructType(region, structTypeStr);
        if (StringUtils.isBlank(schemaOfOneStructType)) {
            log.warn("No schema found for region: {} and addressType: {}", region, structTypeStr);
            return "";
        }
        JSONObject schemaJson = JSON.parseObject(schemaOfOneStructType);

        // 获取地址拼接模板
        String template = schemaJson.getString(templateName);
        if (StringUtils.isBlank(template)) {
            log.warn("No template found in schema for region: {} and addressType: {}", region, structTypeStr);
            return "";
        }

        log.info("Template to use: {}", template);

        // 从extra字段的addressStruct中获取不存在于detailsV2里的地址数据，例如province、mainText等
        Map<String, String> locationPartsInExtra = getFieldsInAddressStruct(extra);
        return replaceTemplate(detailsV2, locationPartsInExtra, template);
    }

    @Override
    public String formatAddressForContentSecurity(UserAddressDetailsV2 detailsV2) {
        String templateName = "";
        String template = configClient.allPossibleDetailsV2Template;
        log.info("Template to use: {}", template);
        // extra字段的addressStruct中没有需要送审的，直接传空map
        return replaceTemplate(detailsV2, new HashMap<>(), template);
    }

    // 根据输入模板，用detailsV2以及locationPartsInExtra里的地址数据拼接需要的字符串
    private String replaceTemplate(UserAddressDetailsV2 detailsV2, Map<String, String> locationPartsInExtra, String template) {
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);

        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String placeholder = matcher.group(1);  // 例如 "buildingName" 或 "unit/floor"

            // 检查是否包含 "/"
            if (placeholder.contains("/")) {
                String[] params = placeholder.split("/");
                String replacement = "";

                // 尝试每个参数，使用第一个有值的参数
                for (String param : params) {
                    param = param.trim(); // 去除可能的空格
                    String value = detailsV2.getField(param);
                    // 如果detailsV2中对应的字段为空，则尝试从extra中获取该字段的值
                    if (StringUtils.isBlank(value)) {
                        value = locationPartsInExtra.get(param);
                    }
                    if (StringUtils.isNotBlank(value)) {
                        replacement = value;
                        log.info("Found value for '{}': '{}'", param, value);
                        break;
                    }
                }

                // 使用 Matcher.quoteReplacement 避免替换字符串中的特殊字符被解释
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            } else {
                // 简单占位符
                String param = placeholder.trim();
                String value = detailsV2.getField(param);
                // 如果detailsV2中对应的字段为空，则尝试从extra中获取该字段的值
                if (StringUtils.isBlank(value)) {
                    value = locationPartsInExtra.get(param);
                }
                String replacement = StringUtils.isNotBlank(value) ? value : "";
                log.debug("Simple placeholder '{}' replaced with '{}'", param, replacement);

                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            }
        }
        matcher.appendTail(sb);
        String result = sb.toString();
        // 清理多余的逗号和空格
        result = cleanupCommas(result);
        log.info("Final formatted address: '{}'", result);
        return result;
    }

    // 辅助方法：清理多余的逗号
    private String cleanupCommas(String input) {
        if (StringUtils.isBlank(input)) {
            return "";
        }

        // 递归清理连续的逗号，但保留逗号周围的空格
        String result = input;
        String previous;
        do {
            previous = result;
            // 匹配逗号后跟任意空格再跟逗号的模式
            result = result.replaceAll(",\\s*,+", ",");
        } while (!result.equals(previous));

        // 2. 删除末尾的逗号和空格
        result = result.replaceAll(",\\s*$", "");

        // 3. 删除开头的逗号和空格
        result = result.replaceAll("^\\s*,", "");

        // 4. 删除首尾空格
        result = result.trim();

        return result;
    }


    @Override
    public boolean validateUserAddressDetailsV2JsonBySchema(String region, String structTypeStr, String userAddressDetailsV2Json, String extra) {
        if (StringUtils.isBlank(region) || StringUtils.isBlank(userAddressDetailsV2Json)) {
            log.warn("Invalid parameters for validateUserAddressDetailsV2BySchema");
            return false;
        }

        UserAddressDetailsV2 detailsV2 = new UserAddressDetailsV2();
        detailsV2.parseFromJson(userAddressDetailsV2Json);

        String schemaOfOneStructType = getUserAddressSchemaByRegionAndStructType(region, structTypeStr);
        if (StringUtils.isBlank(schemaOfOneStructType)) {
            log.warn("No schema found for region: {} and addressType: {}", region, structTypeStr);
            return false;
        }

        JSONObject schemaJson = JSON.parseObject(schemaOfOneStructType);

        // 获取字段定义 - 假设是二维数组
        JSONArray fieldGroups = schemaJson.getJSONArray("fields");

        // 验证每个字段
        List<String> validationErrors = new ArrayList<>();

        // 为了让前端感知每一列每一排分别有哪些字段，fields以二维数组形式给出
        for (int i = 0; i < fieldGroups.size(); i++) {
            JSONArray fields;
            try {
                fields = fieldGroups.getJSONArray(i);
            } catch (Exception e) {
                log.warn("Failed to get field group at index {} for region: {} and addressType: {}",
                        i, region, structTypeStr, e);
                continue;
            }

            if (fields == null || fields.isEmpty()) {
                log.warn("Empty field group at index {} for region: {} and addressType: {}",
                        i, region, structTypeStr);
                continue;
            }

            for (int j = 0; j < fields.size(); j++) {
                JSONObject field = fields.getJSONObject(j);
                String param = field.getString("param");
                String title = field.getString("title");

                if (StringUtils.isBlank(param)) {
                    continue;
                }

                String value = detailsV2.getField(param);

                // 验证必填字段
                boolean isNecessary = field.getBooleanValue("necessary");
                boolean enableSkipCheck = field.getBooleanValue("enableSkipCheck");

                // 从extra获取需要跳过必填项校验的字段
                List<String> paramsSkipList = new ArrayList<>();
                if (StringUtils.isNotBlank(extra)) {
                    try {
                        JSONObject extraJson = JSON.parseObject(extra);
                        if (extraJson != null) {
                            JSONArray skipArray = extraJson.getJSONArray("paramsSkipList");
                            if (skipArray != null) {
                                paramsSkipList = JSON.parseArray(skipArray.toJSONString(), String.class);
                            }
                        }
                    } catch (Exception e) {
                        log.warn("Failed to parse paramsSkipList from extra: {}", extra, e);
                    }
                }

                if (isNecessary && StringUtils.isBlank(value)) {
                    // 如果该字段是可选跳过字段，且用户选择了没有该信息，跳过必填校验
                    if (enableSkipCheck && paramsSkipList.contains(param)) {
                        continue;
                    }
                    validationErrors.add(String.format("Field '%s' (%s) is required but missing", title, param));
                    continue;
                }

                // 如果字段有值，验证最大长度
                if (StringUtils.isNotBlank(value) && field.containsKey("maxLength")) {
                    int maxLength = field.getIntValue("maxLength");
                    if (value.length() > maxLength) {
                        validationErrors.add(String.format("Field '%s' (%s) exceeds maximum length of %d",
                                title, param, maxLength));
                    }
                }
            }
        }

        if (!validationErrors.isEmpty()) {
            log.warn("Validation failed for region: {} and addressType: {}, errors: {}",
                    region, structTypeStr, validationErrors);
            return false;
        }
        return true;
    }

    private Map<String, String> getFieldsInAddressStruct(String extra) {
        Map<String, String> locationPartsInExtra = new HashMap<>();
        if (StringUtils.isNotBlank(extra)) {
            try {
                JSONObject extraJson = JSON.parseObject(extra);
                if (extraJson != null) {
                    // 从extra字段获取addressStruct
                    JSONObject addressStruct = extraJson.getJSONObject("addressStruct");
                    if (addressStruct != null) {
                        // 定义需要提取的字段
                        List<String> fields = configClient.addressStructFieldsForBrief;
                        // 遍历字段并添加非空值到结果Map
                        for (String field : fields) {
                            String value = addressStruct.getString(field);
                            if (StringUtils.isNotBlank(value)) {
                                locationPartsInExtra.put(field, value);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to parse extra JSON: {}", extra, e);
            }
        }
        return locationPartsInExtra;
    }
}
