package com.sankuai.sailortrade.address.server.task.once;

import com.cip.crane.client.spring.annotation.Crane;
import com.dianping.zebra.util.StringUtils;
import com.google.common.collect.Lists;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressExample;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.task.once.param.UserAddressRegionParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
@Slf4j
public class UserAddressRegionJob {

    @Resource
    private UserAddressMapper userAddressMapper;

    private static final int BATCH_SIZE = 300;

    @Crane("user_address_flush_HK_Region")
    public void flushHKRegion(UserAddressRegionParam param) {
        log.info("#UserAddressRegionJob.flushHKRegion begin#");
        List<Long> ids = param.getIds();
        if(CollectionUtils.isEmpty(ids)) {
            return;
        }
        if(StringUtils.isBlank(param.getInternational())) {
            log.warn("#UserAddressRegionJob.flushHKRegion#international is null");
            return;
        }

        List<List<Long>> partitionList = Lists.partition(ids, BATCH_SIZE);
        for (List<Long> list : partitionList) {
            UserAddressExample example = new UserAddressExample();
            example.createCriteria().andIdIn(list);
            UserAddress userAddress = new UserAddress();
            userAddress.setInternational(param.getInternational());
            userAddressMapper.updateByExampleSelective(userAddress, example);
        }
        log.info("#UserAddressRegionJob.flushHKRegion end#");
    }
}
