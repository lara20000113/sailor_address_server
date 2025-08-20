package com.sankuai.sailortrade.address.server.utils;

import org.springframework.util.StringUtils;

/**
 * @author : panzm
 * Created on 2023/1/2
 */
public class StringUtilHelper {

    public static String clearEnterAndTab(String str){
        if(!StringUtils.hasText(str)){
            return str;
        }
        String tmpStr =  str.replaceAll("\r\n", "");
        tmpStr= tmpStr.replaceAll("\n", "");
        tmpStr= tmpStr.replaceAll("\t", "");
        return tmpStr;
    }
}
