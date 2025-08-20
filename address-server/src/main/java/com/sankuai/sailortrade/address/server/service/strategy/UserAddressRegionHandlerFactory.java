package com.sankuai.sailortrade.address.server.service.strategy;

import com.sankuai.meituan.i18n.enums.BizLineEnum;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.service.strategy.impl.GccMegaUserAddressHandler;
import com.sankuai.sailortrade.address.server.service.strategy.impl.HkSaUserAddressHandler;
import com.sankuai.sailortrade.address.server.service.strategy.impl.KeemartAddressBizLineHandler;
import com.sankuai.sailortrade.address.server.service.strategy.impl.KfoodAddressBizLineHandler;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.sankuai.sailortrade.address.server.constant.UserAddressConstant.*;

@Component
@Slf4j
public class UserAddressRegionHandlerFactory {
    @Autowired
    private ConfigClient configClient;
    private final Map<String, IUserAddressRegionHandler> serviceMap;

    @Autowired
    public UserAddressRegionHandlerFactory(HkSaUserAddressHandler hkSaHandler,
                                           GccMegaUserAddressHandler GccMegaHandler) {
        this.serviceMap = new HashMap<>();
        serviceMap.put(HK_SA_TAG, hkSaHandler);
        serviceMap.put(GCC_MEGA_TAG, GccMegaHandler);
    }

    public IUserAddressRegionHandler getHandler(String region) {
        String regionTag = "";
        if (configClient.regionsOfGccMega.contains(ApiContextHelper.getCommonParam().getRegion())) {
            regionTag = GCC_MEGA_TAG;
        } else if (configClient.regionsOfHKSA.contains(ApiContextHelper.getCommonParam().getRegion())) {
            regionTag = HK_SA_TAG;
        }
        IUserAddressRegionHandler handler = serviceMap.getOrDefault(regionTag, serviceMap.get(HK_SA_TAG));
        log.info("RegionHandler region:{}, regionTag:{}, handler:{}", region, regionTag, handler.getClass().getSimpleName());
        return handler;
    }
}
