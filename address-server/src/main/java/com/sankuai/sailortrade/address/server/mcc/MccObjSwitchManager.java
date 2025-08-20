package com.sankuai.sailortrade.address.server.mcc;

public class MccObjSwitchManager {

    static volatile MccObjSwitch mccObjSwitch;

    public static MccObjSwitch getSwitch() {
        if (mccObjSwitch == null) {
            mccObjSwitch = new LionMccObjSwitch();
        }
        return mccObjSwitch;
    }

}
