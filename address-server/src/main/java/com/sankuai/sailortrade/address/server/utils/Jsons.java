package com.sankuai.sailortrade.address.server.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Json静态工具（基于jackson）
 * 考虑到大多数使用场景，所以：反序列化方法会吞掉异常；序列化方法会抛出异常
 * Created by xiewenlong02 on 2018-10-24.
 */
@Slf4j
public class Jsons {
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        //序列化时，跳过null属性
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        //序列化时，遇到空bean（无属性）时不会失败
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        //反序列化时，遇到未知属性（在bean上找不到对应属性）时不会失败
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        //反序列化时，将空数组([])当做null来处理（以便把空数组反序列化到对象属性上——对php生成的json的map属性很有用）
        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true);
        //不通过fields来探测（仅通过标准getter探测）
        mapper.configure(MapperFeature.AUTO_DETECT_FIELDS, false);
    }

    /**
     * Json串转为对象
     */
    public static <T> T parse(String json, TypeReference<T> type) {
        if (StringUtils.isEmpty(json)) {
            return null;
        }
        try {
            return mapper.readValue(json, type);
        } catch (IOException e) {
            log.warn("parse failed. json={} type={} msg={}", json, type.getType(), e.getMessage(), e);
            return null;
        }
    }

    /**
     * 输入流转为对象
     */
    public static <T> T parse(InputStream stream, TypeReference<T> type) {
        try {
            return mapper.readValue(stream, type);
        } catch (IOException e) {
            log.warn("parse failed. type={} msg={}", type.getType(), e.getMessage(), e);
            return null;
        }
    }

    /**
     * 输入流转为对象
     */
    public static <T> T parse(InputStream stream, Class<T> type) {
        try {
            return mapper.readValue(stream, type);
        } catch (IOException e) {
            log.warn("parse failed. type={} msg={}", type, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Json串转为对象List
     */
    public static <T> List<T> parseArray(String json, Class<T> type) {
        if (StringUtils.isEmpty(json)) {
            return Collections.emptyList();
        }
        try {
            CollectionType listType = mapper.getTypeFactory()
                    .constructCollectionType(ArrayList.class, type);
            return mapper.readValue(json, listType);
        } catch (IOException e) {
            log.warn("parseArray failed. type={} msg={}", type, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * 序列化对象转为json-string
     */
    public static String writeToString(Object target) {
        if (target == null) {
            return StringUtils.EMPTY;
        }

        try {
            return mapper.writeValueAsString(target);
        } catch (JsonProcessingException e) {
            log.error("writeToString failed. target={} msg={}", target.getClass(), e.getMessage(), e);
            return StringUtils.EMPTY;
        }
    }

    public static Map<String, Object> readFromString(String target) {
        if (Strings.isNullOrEmpty(target)) {
            return Collections.emptyMap();
        }

        TypeReference<HashMap<String, Object>> typeRef
                = new TypeReference<HashMap<String, Object>>() {
        };

        try {
            return mapper.readValue(target, typeRef);
        } catch (IOException e) {
            log.error("readFromString failed. target={} msg={}", target, e.getMessage(), e);
            return Collections.emptyMap();
        }
    }


    /**
     * Json串转为对象List
     */
    public static JsonNode parseJsonNode(String text) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        try {
            return mapper.readTree(text);
        } catch (IOException e) {
            log.error("parseJsonNode failed. text={} msg={}", text, e.getMessage(), e);
        }
        return null;
    }

    public static <T> T treeToValue(JsonNode jsonNode, Class<T> type) {
        try {
            return mapper.treeToValue(jsonNode, type);
        } catch (IOException e) {
            log.error("treeToValue failed. jsonNode={} msg={}", jsonNode, e.getMessage(), e);
        }
        return null;
    }
}
