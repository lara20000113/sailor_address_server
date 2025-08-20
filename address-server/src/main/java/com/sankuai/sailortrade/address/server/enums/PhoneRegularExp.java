package com.sankuai.sailortrade.address.server.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author : panzm
 * Created on 2023/1/29
 * 参考：https://blog.csdn.net/BestEternity/article/details/112190503
 * https://km.sankuai.com/collabpage/1490834556
 * http://www.jetchen.cn/validate-mobile/
 */
public enum PhoneRegularExp {
    HK("香港", "852","^([4-9])\\d{7}$"),
    Macau("澳门", "853","^([8|6])\\d{7}$"),
    TaiWan("台湾", "886","^[0][2-9]\\d{6,8}$"),
    ChineseMainland("大陆", "86","(^1(3|4|5|6|7|8|9)[0-9]{9}$)|(^0060[0-9]{9}$)"),
    ;
    /**
     * 国际名称
     */
    private String national;

    private String nationalCode;

    /**
     * 正则表达式
     */
    private String regularExp;

    public String getNational() {
        return national;
    }

    public void setNational(String national) {
        this.national = national;
    }

    public String getNationalCode() {
        return nationalCode;
    }

    public void setNationalCode(String nationalCode) {
        this.nationalCode = nationalCode;
    }

    public String getRegularExp() {
        return regularExp;
    }

    public void setRegularExp(String regularExp) {
        this.regularExp = regularExp;
    }

    PhoneRegularExp(String national, String nationalCode, String regularExp) {
        this.national = national;
        this.nationalCode = nationalCode;
        this.regularExp = regularExp;
    }

    /**
     * 一期只有香港地区，此处直接遍历所有枚举
     * 以后可以优化为根据region直接使用对应枚举 (需调研region与枚举是否一一对应)
     *
     * @param nationalCode
     * @param mobileNumber
     * @return
     */
    public static boolean isMobileNumber(String nationalCode, String mobileNumber) {
        for (PhoneRegularExp regularExp : PhoneRegularExp.values()) {
            if (regularExp.getNationalCode().equals(nationalCode)) {
                Pattern pattern = Pattern.compile(regularExp.getRegularExp());
                Matcher matcher = pattern.matcher(mobileNumber);
                // 枚举中把最常用的国际区号拍在前面可以减少校验开销
                return matcher.matches();
            }
        }
        return true;
    }
}
