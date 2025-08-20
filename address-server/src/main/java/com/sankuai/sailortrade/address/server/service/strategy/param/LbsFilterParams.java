package com.sankuai.sailortrade.address.server.service.strategy.param;

import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import lombok.Data;

import java.util.List;

@Data
public class LbsFilterParams {
    private List<UserAddressBo> userAddressBos;
    private String userLatitude;
    private String userLongitude;
    private Long shopId;  // 用于KFood
    private Long poiId;   // 用于Keemart
    private Integer orderSource;
    private Integer saveScene; // kfood场景
    private Integer keemartSceneCode;  // keemart内场景


    // 根据kfood和keemart便捷构建lbsFilterParam
    public static LbsFilterParams forKfood(List<UserAddressBo> userAddressBos,
                                String userLatitude, String userLongitude,
                                Long shopId, Integer orderSource, Integer saveScene) {
        LbsFilterParams params = new LbsFilterParams();
        params.setUserAddressBos(userAddressBos);
        params.setUserLatitude(userLatitude);
        params.setUserLongitude(userLongitude);
        params.setShopId(shopId);
        params.setOrderSource(orderSource);
        params.setSaveScene(saveScene);
        return params;
    }

    public static LbsFilterParams forKeemart(List<UserAddressBo> userAddressBos,
                                  String userLatitude, String userLongitude,
                                  Long poiId, Integer keemartSceneCode) {
        LbsFilterParams params = new LbsFilterParams();
        params.setUserAddressBos(userAddressBos);
        params.setUserLatitude(userLatitude);
        params.setUserLongitude(userLongitude);
        params.setPoiId(poiId);
        params.setKeemartSceneCode(keemartSceneCode);
        return params;
    }
}
