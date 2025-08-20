package com.sankuai.sailortrade.address.dao.mapper;

import com.sankuai.sailortrade.address.dao.domain.UserAddressSchema;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSchemaExample;

import java.util.List;

public interface UserAddressSchemaMapper {
    UserAddressSchema selectByPrimaryKey(Long id);

    List<UserAddressSchema> selectByRegion(String region);

    List<UserAddressSchema> selectByExample(UserAddressSchemaExample example);

    int insertSelective(UserAddressSchema schema);
}
