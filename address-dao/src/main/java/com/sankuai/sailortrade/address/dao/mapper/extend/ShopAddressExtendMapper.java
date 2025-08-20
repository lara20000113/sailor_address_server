package com.sankuai.sailortrade.address.dao.mapper.extend;

import com.sankuai.sailortrade.address.dao.domain.IdMinAndMaxValue;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ShopAddressExtendMapper {
    List<Long> selectShopIdsByPoint(@Param("polygon")String polygon, @Param("cityId")Integer cityId);

    IdMinAndMaxValue getMinAndMaxIds();
//    List<Long> selectByPage(@Param("startIndex") int startIndex, @Param("pageSize") int pageSize);

}
