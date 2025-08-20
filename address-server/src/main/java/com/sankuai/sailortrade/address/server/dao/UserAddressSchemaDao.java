package com.sankuai.sailortrade.address.server.dao;

import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressExample;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSchema;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSchemaExample;
import com.sankuai.sailortrade.address.dao.mapper.UserAddressSchemaMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Repository
public class UserAddressSchemaDao {
    @Resource
    private UserAddressSchemaMapper userAddressSchemaMapper;
    public UserAddressSchema getById(long id) {
        return userAddressSchemaMapper.selectByPrimaryKey(id);
    }
    public List<UserAddressSchema> getByRegion(String region) {
        return userAddressSchemaMapper.selectByRegion(region);
    }

    public List<UserAddressSchema> getAllValidSchemas() {
        UserAddressSchemaExample example = new UserAddressSchemaExample();
        example.createCriteria()
                .andValidEqualTo(true);
        return userAddressSchemaMapper.selectByExample(example);
    }
}
