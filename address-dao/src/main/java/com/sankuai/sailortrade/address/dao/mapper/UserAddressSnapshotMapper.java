package com.sankuai.sailortrade.address.dao.mapper;

import com.dianping.lion.client.api.annotation.Param;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshotExample;

import java.util.List;

public interface UserAddressSnapshotMapper {

    int insert(UserAddressSnapshot record);

    int insertSelective(UserAddressSnapshot record);

    UserAddressSnapshot selectBySnapshotCode(@Param("snapshotCode") String snapshotCode);

    List<UserAddressSnapshot> selectBySnapshotCodes(@Param("snapshotCodes") List<String> snapshotCodes);

    List<UserAddressSnapshot> selectByExample(UserAddressSnapshotExample example);

    void updateExtraById(@Param("id") Long id, @Param("extra") String extra, @Param("utime") Long utime);

}
