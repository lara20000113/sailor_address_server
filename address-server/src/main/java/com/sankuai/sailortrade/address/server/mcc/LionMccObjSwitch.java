package com.sankuai.sailortrade.address.server.mcc;

import com.dianping.lion.client.ConfigRepository;
import com.dianping.lion.client.Lion;

public class LionMccObjSwitch implements MccObjSwitch {

    volatile ConfigRepository configRepository = null;

    public LionMccObjSwitch() {
        this.configRepository = Lion.getConfigRepository();
    }

    public LionMccObjSwitch(String appkey) {
        this.configRepository = Lion.getConfigRepository(appkey);
    }

    public LionMccObjSwitch(String appkey, String group) {
        this.configRepository = Lion.getConfigRepository(appkey, group);
    }

    @Override
    public String getString(String key, String defaultValue) {
        return this.configRepository.get(key, defaultValue);
    }

}
