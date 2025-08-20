package com.sankuai.sailortrade.address.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : panzm
 * Created on 2023/3/20
 */
@Getter
@AllArgsConstructor
public enum AddressPopUpDataScene {
    // 什么场景下获取弹窗 1.首次登录/注册后进入 2.用户定位POI超出服务范围 3.正常场景打开app 4.用户点击地址栏
    // 对应prd说明： https://km.sankuai.com/collabpage/1478268084#id-4.3%20%E5%9C%B0%E5%9D%80%E7%AE%A1%E7%90%86
    FIRST_LOGIN(1),
    OUT_OF_SERVICE(2),
    NORMAL(3),
    CLICK_ADDRESS(4),
    OUT_AREA(5),
    ;
    private final Integer sceneId;

}
