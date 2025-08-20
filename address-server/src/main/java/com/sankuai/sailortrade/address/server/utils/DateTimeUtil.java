package com.sankuai.sailortrade.address.server.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author : panzm
 * Created on 2023/1/4
 */
public class DateTimeUtil {
    /**
     * 将日期时间格式化成yyy-MM-dd HH:mm:ss的格式
     * @param dateTime
     * @return
     */
    public static String formatDateTimeToDateString(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
