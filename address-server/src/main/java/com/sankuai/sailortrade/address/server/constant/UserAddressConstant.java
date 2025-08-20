package com.sankuai.sailortrade.address.server.constant;

import com.google.common.collect.ImmutableMap;
import com.sankuai.sailortrade.address.server.enums.LabelEnum;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * @author : panzm
 * Created on 2023/1/9
 */
public class UserAddressConstant {
    //什么场景下获取用户的所有地址
    public final static Integer GetAllAddressInUserScene_Address_Manager = 1;
    public final static Integer GetAllAddressInUserScene_Submit_Page = 2;
    public final static Integer GetAllAddressInUserScene_First_Page = 3;

    public final static Integer GetAllAddressInUserScene_osg_First_Page = 101;
    public final static Integer GetAllAddressInUserScene_osg_Submit_Page = 102;

    public final static Integer GetAllAddressInUserScene_osg_Return_All = 500;
    public static final Set<Integer> validScenes = new HashSet<>(Arrays.asList(
            GetAllAddressInUserScene_Address_Manager,
            GetAllAddressInUserScene_Submit_Page,
            GetAllAddressInUserScene_First_Page,
            GetAllAddressInUserScene_osg_First_Page,
            GetAllAddressInUserScene_osg_Submit_Page,
            GetAllAddressInUserScene_osg_Return_All
    ));

    public final static double diff_distance_1000 = 1000.0;

    public final static String ZERO = "0";
    public final static String FRONTEND_LBS_UNDIFINED = "undefined";

    public static final Map<Integer, String> labelI18nKeyMap = new ImmutableMap.Builder<Integer, String>()
            .put(LabelEnum.HOME.getCode(), LabelEnum.HOME.getI8nKey())
            .put(LabelEnum.OFFICE.getCode(), LabelEnum.OFFICE.getI8nKey())
            .put(LabelEnum.WORK.getCode(), LabelEnum.WORK.getI8nKey())
            .put(LabelEnum.OTHERS.getCode(), LabelEnum.OTHERS.getI8nKey())
            .build();

    public static final int SAVE_EXTRA_REMAKR_SCENE = 10;

    public final static Byte C_Customer = 1;

    public final static Byte B_Customer = 2;

    public final static Byte D_Customer = 3;

    // keemart 内获取地址列表，新增、修改地址场景 code
    public final static Integer KEEMART_ADDRESS_LIST_SCENE_CODE = 10;
    public final static Integer KEEMART_SAVE_ADDRESS_SCENE_CODE = 11;
    public final static Integer KEEMART_UPDATE_ADDRESS_SCENE_CODE = 12;

    // 香港沙特区域标识
    public final static String HK_SA_TAG = "HK_SA_TAG";
    // Gcc+Mega区域标识
    public final static String GCC_MEGA_TAG = "GCC_MEGA_TAG";

}
