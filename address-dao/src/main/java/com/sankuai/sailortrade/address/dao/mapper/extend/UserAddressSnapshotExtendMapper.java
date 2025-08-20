package com.sankuai.sailortrade.address.dao.mapper.extend;

import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;

import java.util.List;

public interface UserAddressSnapshotExtendMapper {
    int batchUpdateAdminList(List<UserAddressSnapshot> userAddressSnapshotList);
}