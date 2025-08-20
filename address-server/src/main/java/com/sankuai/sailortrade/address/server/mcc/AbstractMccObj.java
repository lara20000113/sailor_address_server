package com.sankuai.sailortrade.address.server.mcc;

import com.google.common.util.concurrent.RateLimiter;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * MCC 缓存对象基础类。提供比较 mcc value 是否变化功能。
 * @create zhangxingye 2019-10-23
 */
public abstract class AbstractMccObj {

    protected static Logger logger = LoggerFactory.getLogger(AbstractMccObj.class);
    protected static RateLimiter errorLogLimiter = RateLimiter.create(3);

    protected String mccKey;

    protected String defaultValue;

    protected String applyMccValue;

    protected boolean initialized = false;

    protected MccObjSwitch mccSwitch;

    public AbstractMccObj(String mccKey, String defaultValue) {
        this(null, mccKey, defaultValue);
    }

    public AbstractMccObj(MccObjSwitch mccSwitch, String mccKey, String defaultValue) {
        this.mccKey = mccKey;
        this.defaultValue = defaultValue;
        this.initialized = false;
        this.mccSwitch = mccSwitch;
    }

    protected AbstractMccObj() {
    }


    public String getMccValue() {
        MccObjSwitch mccSwitch = this.mccSwitch;
        if (mccSwitch == null) {
            mccSwitch = MccObjSwitchManager.getSwitch();
        }
        return mccSwitch.getString(mccKey, defaultValue);
    }

    protected void checkMccValue() {

        String mccValue = null;
        try {
            // 读取配置
            mccValue = getMccValue();
            // 是否初始化过
            if (initialized && StringUtils.equals(mccValue, applyMccValue)) {
                return;
            }
            // 应用
            boolean success = applyNewMccValue(mccValue);
            if (success) {
                String oldValue = this.applyMccValue;
                this.applyMccValue = mccValue;
                this.initialized = true;
                logger.warn("mcc config success. 配置生效。key={}, newvalue={}, oldvalue={}", mccKey, mccValue, oldValue);
            } else {
                if (errorLogLimiter.tryAcquire()) {
                    logger.error("mcc config error. 新配置未生效，兜底使用老配置。key={}, newvalue={}, oldvalue={}", mccKey, mccValue, applyMccValue);
                }
            }
        } catch (Exception e) {
            if (errorLogLimiter.tryAcquire()) {
                logger.error("mcc config error. 新配置未生效，兜底使用老配置。key={}, newvalue={}, oldvalue={}", mccKey, mccValue, applyMccValue, e);
            }
        }

    }

    /**
     * @param newValue
     * @return 成功，返回 true
     */
    abstract protected boolean applyNewMccValue(String newValue);

}