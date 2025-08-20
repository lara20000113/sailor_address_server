package com.sankuai.sailortrade.address.server.mcc;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author zhangchao111
 * @date 2021/6/8 10:39 下午
 */
public class AbstractOrderSwitchObj extends AbstractMccObj {

    Cfg cfg = new Cfg();

    public AbstractOrderSwitchObj(String mccKey, String defaultValue) {
        super(mccKey, defaultValue);
    }

    @Override
    protected boolean applyNewMccValue(String newValue) {
        if (StringUtils.isBlank(newValue)) {
            return false;
        }
        Cfg cfg = JSONObject.parseObject(newValue, Cfg.class);
        this.cfg = cfg;
        return true;
    }

    /**
     * 是否可以展示新上线业务的开关。是否在白名单中；当前用户userId是否在流量范围内；针对未登录用户，通过开关控制
     * {"flowPercent":100,"notLoginUserCanShow":true,"whiteUsers":[123,345]}
     * @return false:不展示新业务
     */
    public boolean canShowNewBizEntry(Long userId) {
        this.checkMccValue();
        if (userId == null || 0L >= userId) {
            return cfg.isNotLoginUserCanShow();
        }
        if (userId % 100 < cfg.getFlowPercent()) {
            return true;
        }
        return cfg.getWhiteUsers().contains(userId);
    }

    /**
     * ***千分比***
     * 是否可以展示新上线业务的开关。是否在白名单中；当前用户userId是否在流量范围内；针对未登录用户，通过开关控制
     * {"flowPercent":1000,"notLoginUserCanShow":true,"whiteUsers":[123,345]}
     * @return false:不展示新业务
     */
    public boolean canShowNewBizEntryByThousand(Long userId) {
        this.checkMccValue();
        if (userId == null || 0L >= userId) {
            return cfg.isNotLoginUserCanShow();
        }
        if (userId % 1000 < cfg.getFlowPercent()) {
            return true;
        }
        return cfg.getWhiteUsers().contains(userId);
    }


    @Data
    public static class Cfg {
        /**
         * user白名单
         */
        protected List<Long> whiteUsers;
        /**
         * 流量, uid最后两位取余
         */
        protected int flowPercent;
        /**
         * 对于未登录是否露出业务
         */
        protected boolean notLoginUserCanShow;
    }

}