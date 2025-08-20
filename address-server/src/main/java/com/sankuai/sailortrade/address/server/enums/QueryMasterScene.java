package com.sankuai.sailortrade.address.server.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author ZhengXu
 * @date 2023/4/19 7:51 下午
 */
@Getter
@AllArgsConstructor
public enum QueryMasterScene {

    B_ASYNC_SHOP_ADDRESS_BACK_QUERY(1001, "B端异步监听商家地址变更回查"),
    ;

    private Integer scene;

    private String desc;

    public static boolean checkScene(Integer masterScene) {
        Set<Integer> collect = Arrays.stream(QueryMasterScene.values()).map(QueryMasterScene::getScene).collect(Collectors.toSet());
        return collect.contains(masterScene);
    }

}
