package com.sankuai.sailortrade.address.server.constant;

import java.util.HashMap;
import java.util.Map;

public class UserAddressSchemaConstant {
    // 定义structType常量
    public final static Byte STRUCT_TYPE_APARTMENT = 2;
    public final static Byte STRUCT_TYPE_HOUSE = 3;
    public final static Byte STRUCT_TYPE_OFFICE = 4;

    // 定义structType对应建筑类型
    public final static String ADDRESS_TYPE_APARTMENT = "Apartment";
    public final static String ADDRESS_TYPE_HOUSE = "House";
    public final static String ADDRESS_TYPE_OFFICE = "Office";

    public static final Map<Byte, String> structTypeMap = new HashMap<>();

    static {
        structTypeMap.put(STRUCT_TYPE_APARTMENT, ADDRESS_TYPE_APARTMENT);
        structTypeMap.put(STRUCT_TYPE_HOUSE, ADDRESS_TYPE_HOUSE);
        structTypeMap.put(STRUCT_TYPE_OFFICE, ADDRESS_TYPE_OFFICE);
    }

    public static final String BUILDING_NAME = "buildingName";
    // 地址长文本 模板名
    public final static String COMBINED_ADDRESS_BRIEF_TEMPLATE= "combinedAddressBriefTemplate";
    // 拼接后详细地址 模板名
    public final static String COMBINED_ADDRESS_DETAIL_TEMPLATE = "combinedAddressDetailTemplate";
}
