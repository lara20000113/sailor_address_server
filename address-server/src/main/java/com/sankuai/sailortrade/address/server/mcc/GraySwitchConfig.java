package com.sankuai.sailortrade.address.server.mcc;

/**
 * @author ZhengXu
 * @date 2023/6/13 1:42 下午
 */
public class GraySwitchConfig {

    public static final String DEFAULT_SWITCH = "{\"flowPercent\":-1,\"notLoginUserCanShow\":false,\"whiteUsers\":[]}";

    /**
     * 用户地址条数限制灰度开关
     */
    public static final AbstractOrderSwitchObj USER_ADDRESS_COUNT_LIMIT_GRAY_SWITCH = new AbstractOrderSwitchObj("user.address.count.limit.gray.switch", DEFAULT_SWITCH);

    /**
     * 门店地址双语灰度开关
     */
    public static final AbstractOrderSwitchObj SHOP_ADDRESS_I18N_GRAY_SWITCH = new AbstractOrderSwitchObj("shop.address.i18n.gray.switch", DEFAULT_SWITCH);

    /**
     * 地址反查距离灰度开关
     */
    public static final AbstractOrderSwitchObj USER_ADDRESS_CHECK_DISTANCE_GRAY_SWITCH = new AbstractOrderSwitchObj("user.address.check.distance.gray.switch", DEFAULT_SWITCH);

    /**
     * 地址结构化反查距离逻辑灰度开关
     */
    public static final AbstractOrderSwitchObj USER_ADDRESS_STRUCT_V3_CHECK_DISTANCE_GRAY_SWITCH = new AbstractOrderSwitchObj("user.address.struct.v3.check.distance.gray.switch", DEFAULT_SWITCH);

    /**
     * 敏感信息明文停写控制
     */
    public static final AbstractOrderSwitchObj STOP_WRITING_SENSITIVE_FIELDS = new AbstractOrderSwitchObj("stop_writing_sensitive_fields", DEFAULT_SWITCH);
    /**
     * 敏感信息支持写密文
     */
    public static final AbstractOrderSwitchObj SUPPORT_SENSITIVE_DATA_WRITE = new AbstractOrderSwitchObj("support_sensitive_data_write", DEFAULT_SWITCH);

    /**
     * 敏感信息的读取通过密文提供
     */
    public static final AbstractOrderSwitchObj SUPPORT_SENSITIVE_DATA_READ_BY_CIPHER_TEXT = new AbstractOrderSwitchObj("support_sensitive_data_read_by_cipher_text", DEFAULT_SWITCH);

    /**
     * 写快照灰度开关
     */
    public static final AbstractOrderSwitchObj USER_ADDRESS_SNAPSHOT_GRAY_SWITCH = new AbstractOrderSwitchObj("user_address_snapshot_gray_switch", DEFAULT_SWITCH);

    public static final AbstractOrderSwitchObj USER_ADDRESS_SNAPSHOT_TO_TS_GRAY_SWITCH = new AbstractOrderSwitchObj("user_address_snapshot_to_ts_gray_switch", DEFAULT_SWITCH);

    /**
     * 停写address_location明文
     */
    public static final AbstractOrderSwitchObj STOP_WRITING_ADDRESS_LOCATION_SENSITIVE_FIELDS = new AbstractOrderSwitchObj("stop_writing_address_location_sensitive_fields", DEFAULT_SWITCH);

    /**
     * address_location的读取通过密文提供
     */
    public static final AbstractOrderSwitchObj SUPPORT_ADDRESS_LOCATION_READ_BY_CIPHER_TEXT = new AbstractOrderSwitchObj("support_address_location_read_by_cipher_text", DEFAULT_SWITCH);

    public static final AbstractOrderSwitchObj UPDATE_EXTRA_IMG_ANTIFRAUD = new AbstractOrderSwitchObj("update_extra_img_antifraud", DEFAULT_SWITCH);

    /**
     * 兼容小象功能向V2接口迁移灰度开关
     */
    public static final AbstractOrderSwitchObj USER_ADDRESS_V2_MIGRATION_GRAY_SWITCH = new AbstractOrderSwitchObj("user_address_v2_migration_gray_switch", DEFAULT_SWITCH);

    /**
     * 雪花模式批量获取id灰度开关
     */
    public static final AbstractOrderSwitchObj LEAF_ID_BATCH_GENERATOR_GRAY_SWITCH = new AbstractOrderSwitchObj("leaf_id_batch_generator_gray_switch", DEFAULT_SWITCH);

}
