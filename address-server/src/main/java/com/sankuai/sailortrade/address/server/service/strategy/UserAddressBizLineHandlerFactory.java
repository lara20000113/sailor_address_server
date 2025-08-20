package com.sankuai.sailortrade.address.server.service.strategy;

import com.sankuai.meituan.i18n.enums.BizLineEnum;
import com.sankuai.sailortrade.address.server.service.strategy.impl.KeemartAddressBizLineHandler;
import com.sankuai.sailortrade.address.server.service.strategy.impl.KfoodAddressBizLineHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class UserAddressBizLineHandlerFactory {
    private final Map<String, IUserAddressBizLineHandler> serviceMap;

    @Autowired
    public UserAddressBizLineHandlerFactory(KfoodAddressBizLineHandler kfoodHandler,
                                            KeemartAddressBizLineHandler keemartHandler) {
        this.serviceMap = new HashMap<>();
        serviceMap.put(BizLineEnum.KFOOD.getCode(), kfoodHandler);
        serviceMap.put(BizLineEnum.KEEMART.getCode(), keemartHandler);
    }

    public IUserAddressBizLineHandler getService(String bizLine) {
        return serviceMap.getOrDefault(bizLine, serviceMap.get(BizLineEnum.KFOOD.getCode()));
    }
}
