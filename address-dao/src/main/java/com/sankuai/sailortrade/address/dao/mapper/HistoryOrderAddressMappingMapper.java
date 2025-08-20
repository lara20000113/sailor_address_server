package com.sankuai.sailortrade.address.dao.mapper;

import com.sankuai.sailortrade.address.dao.domain.HistoryOrderAddressMapping;
import com.sankuai.sailortrade.address.dao.domain.HistoryOrderAddressMappingExample;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface HistoryOrderAddressMappingMapper {
    long countByExample(HistoryOrderAddressMappingExample example);

    int deleteByExample(HistoryOrderAddressMappingExample example);

    int deleteByPrimaryKey(Long id);

    int insert(HistoryOrderAddressMapping record);

    int insertSelective(HistoryOrderAddressMapping record);

    List<HistoryOrderAddressMapping> selectByExample(HistoryOrderAddressMappingExample example);

    HistoryOrderAddressMapping selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") HistoryOrderAddressMapping record, @Param("example") HistoryOrderAddressMappingExample example);

    int updateByExample(@Param("record") HistoryOrderAddressMapping record, @Param("example") HistoryOrderAddressMappingExample example);

    int updateByPrimaryKeySelective(HistoryOrderAddressMapping record);

    int updateByPrimaryKey(HistoryOrderAddressMapping record);

    int batchInsert(@Param("list") List<HistoryOrderAddressMapping> list);

    /**
     * 查询最大ID记录的订单ID
     *
     * @return 最大ID记录的订单ID
     */
    @Select("SELECT order_id FROM history_order_address_mapping WHERE id = (SELECT MAX(id) FROM history_order_address_mapping)")
    Long selectOrderIdWithMaxId();

    // 直接查询最大订单id，耗时大概是100ms
    @Select("SELECT MAX(order_id) FROM history_order_address_mapping")
    Long selectMaxOrderId();
}