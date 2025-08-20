package com.sankuai.sailortrade.address.server.service;

import com.sankuai.sailortrade.address.client.user.response.snapshot.UserAddressSnapshotDto;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.server.bo.ImgBizData;

import java.util.List;

public interface UserAddressSnapshotService {
    UserAddressSnapshotDto getBySnapshotCode(String addressSnapshotCode);

    UserAddressSnapshotDto getBySnapshotCodeFromTokenService(String addressSnapshotCode);

    List<UserAddressSnapshotDto> batchGetBySnapshotCode(List<String> addressSnapshotCodes);

    List<UserAddressSnapshotDto> batchGetBySnapshotCodeFromTokenService(List<String> addressSnapshotCodes);

    void updateSnapshotAddressImgs(String addressSnapshotCode, List<String> passImgs, List<String> notPassImgs);

    void updateSnapshotAddressImgsV2(UserAddress userAddress);

    void deleteCache(String addressSnapshotCode);
}
