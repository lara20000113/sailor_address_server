package com.sankuai.sailortrade.address.dao.mapper.extend;

import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author : panzm
 * Created on 2023/6/14
 */
public interface UserAddressExtendMapper {

    int batchUpdateAdminList(List<UserAddress> userAddressList);
}
