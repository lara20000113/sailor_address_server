package com.sankuai.sailortrade.address.server.dto;

import com.sankuai.meituan.i18n.constant.MLocale;
import com.sankuai.sailortrade.address.server.constant.CommonConstant;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.mcc.GraySwitchConfig;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.Data;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.Objects;

/**
 * @author ZhengXu
 * @date 2023/7/4 11:16 上午
 */
@Data
public class ShopAddressExtraDTO {

    private Map<String, String> addressNameI18n;

    public static Map<String, String> convert2AddressNameI18n(String extra) {
        ShopAddressExtraDTO extraDTO = Jsons.parse(extra, ShopAddressExtraDTO.class);
        if (Objects.isNull(extraDTO)) {
            return null;
        }
        return extraDTO.getAddressNameI18n();
    }

    public static String convert2AddressName(String extra, String addressName, String locale, Long shopId) {
        // 门店地址双语开关
        Boolean bilingualSwitch = LionKeyEnum.SHOP_ADDRESS_BILINGUAL_SWITCH.getBooleanValue();
        if (!bilingualSwitch) {
            return addressName;
        }

        boolean graySwitch = GraySwitchConfig.SHOP_ADDRESS_I18N_GRAY_SWITCH.canShowNewBizEntry(shopId);
        if (!graySwitch) {
            return addressName;
        }

        ShopAddressExtraDTO extraDTO = Jsons.parse(extra, ShopAddressExtraDTO.class);
        if (Objects.isNull(extraDTO)) {
            return addressName;
        }

        MLocale currentLocale = MLocale.getCurrentLocale();
        String localeInMtrace = currentLocale.getLocale();

        String finalLocale = StringUtils.isNotEmpty(locale) ? locale : localeInMtrace;

        Map<String, String> addressNameI18n = extraDTO.getAddressNameI18n();
        if (MapUtils.isEmpty(addressNameI18n)) {
            return addressName;
        }
        String text = addressNameI18n.get(finalLocale);

        if (StringUtils.isEmpty(text)) {
            text = addressNameI18n.get(CommonConstant.SHOP_ADDRESS_NAME_I18N_DEFAULT_KEY);
        }

        return StringUtils.isNotEmpty(text) ? text : addressName;
    }

    public static String convert2Extra(Map<String, String> addressNameI18n) {
        ShopAddressExtraDTO extraDTO = new ShopAddressExtraDTO();
        if (MapUtils.isNotEmpty(addressNameI18n)) {
            extraDTO.setAddressNameI18n(addressNameI18n);
        }
        return Jsons.writeToString(extraDTO);
    }

}
