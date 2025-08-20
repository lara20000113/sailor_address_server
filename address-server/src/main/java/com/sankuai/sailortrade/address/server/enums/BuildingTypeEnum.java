package com.sankuai.sailortrade.address.server.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 建筑类型枚举
 */
@Getter
public enum BuildingTypeEnum {
    APARTMENT("Apartment", "公寓"),
    HOUSE("House", "住宅"),
    OFFICE("Office", "办公室"),
    OTHER("Other", "其他建筑类型");

    private final String code;
    private final String desc;

    // 缓存code到枚举的映射，提高查询效率
    private static final Map<String, BuildingTypeEnum> CODE_MAP = new HashMap<>();

    static {
        for (BuildingTypeEnum type : values()) {
            CODE_MAP.put(type.getCode(), type);
        }
    }

    BuildingTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     */
    public static BuildingTypeEnum getByCode(String code) {
        if (code == null) {
            return OTHER;
        }
        return CODE_MAP.getOrDefault(code, OTHER);
    }

    /**
     * 是否有效的建筑类型
     */
    public static boolean isValid(String code) {
        return code != null && CODE_MAP.containsKey(code);
    }

    @Override
    public String toString() {
        return this.code;
    }
}
