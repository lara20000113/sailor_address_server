package com.sankuai.sailortrade.address.server.dao;

import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressExample;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressMapper;
import com.sankuai.sailortrade.address.server.service.SensitiveDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@Slf4j
@Repository
public class UserAddressDao {
    @Resource
    private UserAddressMapper userAddressMapper;
    @Autowired
    private SensitiveDataService sensitiveDataService;

    public int insert(UserAddress userAddress) {
        sensitiveDataService.sensitiveDataWriteHandle(userAddress);
        return userAddressMapper.insertSelective(userAddress);
    }

    public int insertV2(UserAddress userAddress) {
        return userAddressMapper.insertSelective(userAddress);
    }

    public UserAddress getByIdAndUserId(Long id, Long userId) {
        if(id == null) {
            return null;
        }
        UserAddress userAddress = userAddressMapper.selectByPrimaryKey(id);
        if (userAddress != null && userAddress.getValid()) {
            if (userAddress.getUserId().equals(userId)) {
                sensitiveDataService.sensitiveDataReadHandle(userAddress);
                return userAddress;
            }
        }
        return null;
    }

    public int updateById(UserAddress userAddress) {
        sensitiveDataService.sensitiveDataWriteHandle(userAddress);
        return userAddressMapper.updateByPrimaryKeySelective(userAddress);
    }

    public int updateByIdV2(UserAddress userAddress) {
        return userAddressMapper.updateByPrimaryKeySelective(userAddress);
    }

    public void setAddressInvalid(long addressId) {
        UserAddress userAddress = new UserAddress();
        userAddress.setId(addressId);
        userAddress.setUtime(Instant.now().toEpochMilli());
        userAddress.setValid(false);
        userAddressMapper.updateByPrimaryKeySelective(userAddress);
    }

    public void setAllAddressInvalid(long userId) {
        UserAddressExample example = new UserAddressExample();
        example.createCriteria().andUserIdEqualTo(userId);
        UserAddress userAddress = new UserAddress();
        userAddress.setUtime(Instant.now().toEpochMilli());
        userAddress.setValid(false);
        userAddressMapper.updateByExampleSelective(userAddress, example);
    }

    public List<UserAddress> getByUserId(Long userId) {

        UserAddressExample example = new UserAddressExample();
        example.createCriteria()
                .andUserIdEqualTo(userId)
                .andValidEqualTo(true);
        List<UserAddress> result = userAddressMapper.selectByExample(example);
        sensitiveDataService.sensitiveDataReadHandle(result);
        return result;
    }

    public List<UserAddress> scanById(long beginId, long endId, int limit) {
        UserAddressExample example = new UserAddressExample();
        example.createCriteria()
                .andIdGreaterThan(beginId)
                .andIdLessThanOrEqualTo(endId);
        example.setOrderByClause("id asc limit " + limit);
        List<UserAddress> result = userAddressMapper.selectByExample(example);
        sensitiveDataService.sensitiveDataReadHandle(result);
        return result;
    }


    public UserAddress getById(long addressId) {
        return userAddressMapper.selectByPrimaryKey(addressId);
    }

    public void updateExtraById(long addressId, String updateExtra) {
        UserAddress userAddress = new UserAddress();
        userAddress.setExtra(updateExtra);
        userAddress.setId(addressId);
        userAddress.setUtime(System.currentTimeMillis());
        userAddressMapper.updateByPrimaryKeySelective(userAddress);
    }

    /**
     * 批量查询用户地址
     */
    public List<UserAddress> batchQueryByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        UserAddressExample example = new UserAddressExample();
        example.createCriteria().andIdIn(ids);
        return userAddressMapper.selectByExample(example);
    }

    /**
     * 返回在某些region的用户地址
     */
    public List<UserAddress> getByUserIdAndRegion(Long userId, List<String> regionList) {

        UserAddressExample example = new UserAddressExample();
        example.createCriteria()
                .andUserIdEqualTo(userId)
                .andRegionIn(regionList)
                .andValidEqualTo(true);
        List<UserAddress> result = userAddressMapper.selectByExample(example);
        sensitiveDataService.sensitiveDataReadHandle(result);
        return result;
    }
}
