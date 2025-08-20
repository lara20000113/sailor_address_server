package com.sankuai.sailortrade.address.server.utils;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.meituan.inf.xmdlog.XMDLogFormat;
import com.sankuai.sailortrade.address.dao.domain.ShopAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * @author ZhengXu
 * @date 8/10/21 7:09 PM
 */
public class LoggerUtils {

    private static final Logger User_Change_Log_Data_Report_Logger = LoggerFactory.getLogger("User_Change_Log_Data_Report_Logger");

    /**
     * 序列化对象字段驼峰转下划线格式
     */
    private static Gson underScoresGson;

    private static Gson getUnderScoresGson(){
        if (Objects.nonNull(underScoresGson)){
            return underScoresGson;
        }

        synchronized (LoggerUtils.class){
            if (Objects.nonNull(underScoresGson)){
                return underScoresGson;
            }
            GsonBuilder gsonBuilder = new GsonBuilder();

            gsonBuilder.setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES);

            underScoresGson = gsonBuilder.create();
        }

        return underScoresGson;
    }

    public static void loggerShopAddressChangeLog(ShopAddress shopAddress) {
        AddressChangeLogDTO addressChangeLogDTO = new AddressChangeLogDTO();

        addressChangeLogDTO.setType("shop");
        addressChangeLogDTO.setTypeId(String.valueOf(shopAddress.getShopId()));
        addressChangeLogDTO.setAddressId(String.valueOf(shopAddress.getId()));
        addressChangeLogDTO.setData(shopAddress);

        doDataReport(addressChangeLogDTO);
    }

    public static void loggerUserAddressChangeLog(UserAddress userAddress) {
        AddressChangeLogDTO addressChangeLogDTO = new AddressChangeLogDTO();

        addressChangeLogDTO.setType("user");
        addressChangeLogDTO.setTypeId(String.valueOf(userAddress.getUserId()));
        addressChangeLogDTO.setAddressId(String.valueOf(userAddress.getId()));
        addressChangeLogDTO.setData(userAddress);

        doDataReport(addressChangeLogDTO);
    }

    private static void doDataReport(AddressChangeLogDTO addressChangeLogDTO){
        String log = XMDLogFormat.build()
                .putJson(getUnderScoresGson().toJson(addressChangeLogDTO))
                .message("User_Change_Log_Data_Report_Logger");
        User_Change_Log_Data_Report_Logger.info(log);
    }

    @Data
    public static class AddressChangeLogDTO {

        private String type;

        private String typeId;

        private String addressId;

        private Object data;

    }

}
