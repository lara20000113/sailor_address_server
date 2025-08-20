package com.sankuai.sailortrade.address.server.enums;


import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author : panzm
 * Created on 2023/1/9
 */
public enum I18nEnum {
    WELCOME_TITLE( "address_chooseaddress_title1"),
    WELCOME_SUB_TITLE( "address_chooseaddress_subtitle1"),

    OUT_OF_AREA_TITLE( "address_chooseaddress_title2"),
    OUT_OF_AREA_SUB_TITLE( "address_chooseaddress_subtitle2"),

    WELCOME_BACK_TITLE( "address_chooseaddress_title3"),
    WELCOME_BACK_SUB_TITLE( "address_chooseaddress_subtitle3"),

    WELCOME_TITLE2( "address_chooseaddress_title4"),
    MAKE_SURE_TITLE( "address_chooseaddress_title5"),


    USE_CURRENT_POI( "address_chooseaddress_choice_usingcurrentpoi"),
    RELOCATE( "page_locationservice_relocate"),
    USE_OTHER_POI( "address_chooseaddress_choice_usingotherPOI"),
    ENABLE_CURRENT_POI("page_locationservice_enablelocation"),

    NOT_COMPLETE_ERROR( "address_addresspage_infoincompletetoast"),
    PHONE_NUMBER_ERROR( "address_addresspage_phonenumberverificationtoast"),
    OUT_OF_AREA_ERROR( "address_outofserviceareatoast"),

    //通用的参数错误
    PARAM_ERROR_COMMON("order_systemerrortoast"),

    /**
     * 填入内容含有不规范内容，请修改后重试
     */
    INPUT_CONTENT_HAS_BAD_WORDS("basic_addresspage_contentsafetycheck1"),
    /**
     * 收货人地址包含敏感词汇toast文案
     */
    HOUSE_NUMBER_HAS_BAD_WORDS( "basic_addresspage_contentsafetycheck2"),
    /**
     * 联系人姓名、收货人地址都包含敏感词汇toast文案
     */
    CONTACT_NAME_AND_HOUSE_NUMBER_HAS_BAD_WORDS( "basic_addresspage_contentsafetycheck3"),

    //地址反查校验弹窗标题
    ADDRESS_CHECK_POP_TITLE("basic_accurate"),
    //地址反查校验弹窗识别提示
    ADDRESS_CHECK_RECOGNIZE_PROMPT("basic_recognize_address"),
    CONFIRM_LOCATION("page_locationservice_pleaseconfirmlocation"),
    CONFIRM_NEARBY_RESTAURANT("page_locationservice_confirmlocationtofindrestaurants"),

    HOME_ADDRESS_RELOCATION_REMIND_TITLE("homepage_address_farwayremind"),
    HOME_ADDRESS_RELOCATION_REMIND_CHANGEADDR_TITLE("homepage_address_farwayremind_changeaddress"),

    ;


    private final String key;

    I18nEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }



    private static final Map<String, I18nEnum> DESC_MAP = Arrays.stream(I18nEnum.values())
            .collect(Collectors.toMap(I18nEnum::getKey, Function.identity()));
    public static I18nEnum getEnumByKey(String key) {
        return DESC_MAP.get(key);
    }


    @Override
    public String toString() {
        return "I18nEnum{" +
                ", key='" + key + '\'' +
                '}';
    }
}
