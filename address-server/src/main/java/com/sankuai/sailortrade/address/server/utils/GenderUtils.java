package com.sankuai.sailortrade.address.server.utils;


/**
 * @author : panzm
 * Created on 2023/1/2
 */
public class GenderUtils {
    /**
     * 先生
     */
    public final static int MALE = 1;
    /**
     * 女士
     */
    public final static int FEMALE = 2;

    public final static String MALE_STRING = "先生";
    public final static String FEMALE_STRING = "女士";




    public static String getGenderString(int genderId) {
        if (genderId > 0) {
            if (genderId == FEMALE) {
                return FEMALE_STRING;
            } else {
                return MALE_STRING;
            }
        } else {
            return "";
        }

    }

}
