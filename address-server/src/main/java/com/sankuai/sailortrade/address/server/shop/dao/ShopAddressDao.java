package com.sankuai.sailortrade.address.server.shop.dao;

import com.dianping.zebra.group.router.ZebraForceMasterHelper;
import com.sankuai.sailortrade.address.dao.domain.IdMinAndMaxValue;
import com.sankuai.sailortrade.address.dao.domain.ShopAddress;
import com.sankuai.sailortrade.address.dao.domain.ShopAddressExample;
import com.sankuai.sailortrade.address.dao.mapper.extend.ShopAddressExtendMapper;
import com.sankuai.sailortrade.address.dao.mapper.ShopAddressMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author : panzm
 * Created on 2023/1/13
 */
@Slf4j
@Repository
public class ShopAddressDao {
    @Resource
    private ShopAddressMapper shopAddressMapper;

    @Resource
    private ShopAddressExtendMapper shopAddressExtendMapper;

    public ShopAddress getShopAddress(Long shopId, Boolean fromMaster) {
        try {
            if (Objects.nonNull(fromMaster) && fromMaster) {
                ZebraForceMasterHelper.forceMasterInLocalContext();
            }
            ShopAddressExample example = new ShopAddressExample();
            example.createCriteria()
                    .andShopIdEqualTo(shopId)
                    .andValidEqualTo(true);
            List<ShopAddress> shopAddresses = shopAddressMapper.selectByExample(example);
            return CollectionUtils.isEmpty(shopAddresses) ? null : shopAddresses.get(0);
        } finally {
            ZebraForceMasterHelper.clearLocalContext();
        }
    }

    public List<ShopAddress> batchGetShopAddress(List<Long> shopIds, Boolean fromMaster) {
        if (CollectionUtils.isEmpty(shopIds)) {
            return new ArrayList<>();
        }
        if (Objects.nonNull(fromMaster) && fromMaster) {
            ZebraForceMasterHelper.forceMasterInLocalContext();
        }
        ShopAddressExample example = new ShopAddressExample();
        example.createCriteria()
                .andShopIdIn(shopIds)
                .andValidEqualTo(true);
        return shopAddressMapper.selectByExample(example);
    }


    public int save(ShopAddress shopAddress) {
        return shopAddressMapper.insertSelective(shopAddress);
    }

    public int update(ShopAddress shopAddress) {
        ShopAddressExample example = new ShopAddressExample();
        example.createCriteria()
                .andShopIdEqualTo(shopAddress.getShopId())
                .andValidEqualTo(true);
        return shopAddressMapper.updateByExampleSelective(shopAddress, example);
    }


    public List<Long> getShopIdListByPoint(String polygon, Integer cityId) {
        return shopAddressExtendMapper.selectShopIdsByPoint(polygon, cityId);
    }

    public IdMinAndMaxValue getIdMinAndMaxIds(){
        return shopAddressExtendMapper.getMinAndMaxIds();
    }

    public List<ShopAddress> getShopIdByRange(long minId, long maxId){
        ShopAddressExample example = new ShopAddressExample();
        example.createCriteria()
                .andIdBetween(minId, maxId)
                .andValidEqualTo(true);
        return shopAddressMapper.selectByExample(example);
    }
}
