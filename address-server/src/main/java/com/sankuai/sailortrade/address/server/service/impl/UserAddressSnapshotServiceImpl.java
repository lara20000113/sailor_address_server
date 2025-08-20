package com.sankuai.sailortrade.address.server.service.impl;

import com.dianping.rhino.annotation.Retry;
import com.dianping.rhino.annotation.Rhino;
import com.sankuai.sailortrade.address.client.user.enums.ImgStatusEnum;
import com.sankuai.sailortrade.address.client.user.response.snapshot.UserAddressSnapshotDto;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.server.bo.ImgBizData;
import com.sankuai.sailortrade.address.server.constant.CommonConstant;
import com.sankuai.sailortrade.address.server.converter.UserAddressSnapshotConvert;
import com.sankuai.sailortrade.address.server.dao.UserAddressSnapshotDao;
import com.sankuai.sailortrade.address.server.dto.UserAddressSnapshotCacheDTO;
import com.sankuai.sailortrade.address.server.enums.ImgItem;
import com.sankuai.sailortrade.address.server.enums.TokenPlainType;
import com.sankuai.sailortrade.address.server.exception.BizRetryException;
import com.sankuai.sailortrade.address.server.remote.TokenRemoteService;
import com.sankuai.sailortrade.address.server.service.UserAddressSnapshotService;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author suzhe06
 */
@Rhino
@Slf4j
public class UserAddressSnapshotServiceImpl implements UserAddressSnapshotService {

    @Autowired
    private UserAddressSnapshotDao userAddressSnapshotDao;

    @Autowired
    private UserAddressSnapshotQuery snapshotQueryService;

    @Autowired
    private UserAddressSnapshotConvert snapshotConvert;

    @Autowired
    private TokenRemoteService tokenRemoteService;

    @Override
    public UserAddressSnapshotDto getBySnapshotCode(String addressSnapshotCode) {
        UserAddressSnapshotCacheDTO cacheDTO = snapshotQueryService.querySnapshot(addressSnapshotCode);
        return snapshotConvert.transCacheToSnapshotDto(cacheDTO);
    }

    @Override
    public UserAddressSnapshotDto getBySnapshotCodeFromTokenService(String addressSnapshotCode) {
        String tokenData = tokenRemoteService.fetchData(addressSnapshotCode, TokenPlainType.ADDRESS);
        return null;
    }

    @Override
    public List<UserAddressSnapshotDto> batchGetBySnapshotCode(List<String> addressSnapshotCodes) {
        if (CollectionUtils.isEmpty(addressSnapshotCodes)) {
            return Collections.emptyList();
        }
        Map<String, UserAddressSnapshotCacheDTO> snapshotMap = snapshotQueryService.querySnapshots(addressSnapshotCodes);
        return snapshotConvert.transCacheToSnapshotDtoList(snapshotMap.values());
    }

    @Override
    public List<UserAddressSnapshotDto> batchGetBySnapshotCodeFromTokenService(List<String> addressSnapshotCodes) {
        List<String> tokenData = tokenRemoteService.batchFetchData(addressSnapshotCodes, TokenPlainType.ADDRESS);
        return tokenData.stream()
                .map(data -> Jsons.parse(data, UserAddressSnapshotDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Retry(rhinoKey = "updateSnapshotAddressImgs", retryOnExceptions = {BizRetryException.class})
    public void updateSnapshotAddressImgs(String addressSnapshotCode, List<String> passImgs, List<String> notPassImgs) {
        if (StringUtils.isBlank(addressSnapshotCode)) {
            log.info("#UserAddressSnapshotServiceImpl.updateSnapshotAddressImgs# current address no snapshot code, skip");
            return;
        }
        UserAddressSnapshot userAddressSnapshot = userAddressSnapshotDao.selectBySnapshotCode(addressSnapshotCode);
        if (Objects.isNull(userAddressSnapshot)) {
            log.error("#AddressRiskControlConsumer.recvMessage# current address no snapshot, skip");
            throw new BizRetryException("");
        }
        Map<String, Object> map = Jsons.readFromString(userAddressSnapshot.getExtra());
        List<Map<String, Object>> currentImgInDB = (List<Map<String, Object>>) map.get(CommonConstant.IMGS);
        if (!map.containsKey(CommonConstant.IMGS) || CollectionUtils.isEmpty(currentImgInDB)) {
            log.info("#UserAddressSnapshotServiceImpl.updateSnapshotAddressImgs# current address no imgs in db, skip");
            return;
        }
        List<ImgItem> updateImgs = new ArrayList<>();
        for (Map<String, Object> item : currentImgInDB) {
            ImgItem updateItem = new ImgItem();
            String url = (String) item.get("url");
            int status = (int) Optional.ofNullable(item.get("status")).orElse(ImgStatusEnum.WAITING_AUDIT.getCode());
            if (passImgs.contains(url)) {
                status = ImgStatusEnum.AUDIT_PASS.getCode();
            } else if (notPassImgs.contains(url)) {
                status = ImgStatusEnum.AUDIT_REJECT.getCode();
            }
            updateItem.setUrl(url);
            updateItem.setStatus(status);
            updateImgs.add(updateItem);
        }
        map.put(CommonConstant.IMGS, updateImgs);
        String updateExtra = Jsons.writeToString(map);
        userAddressSnapshotDao.updateExtraById(userAddressSnapshot.getId(), updateExtra);
        deleteCache(addressSnapshotCode);
        log.info("#UserAddressSnapshotServiceImpl.updateSnapshotAddressImgs# finish");
    }

    @Override
    public void deleteCache(String addressSnapshotCode) {
        snapshotQueryService.deleteCache(addressSnapshotCode);
    }

    @Override
    @Retry(rhinoKey = "updateSnapshotAddressImgsV2", retryOnExceptions = {BizRetryException.class})
    public void updateSnapshotAddressImgsV2(UserAddress userAddress) {
        String addressSnapshotCode = userAddress.getAddressSnapshotCode();
        if (StringUtils.isBlank(addressSnapshotCode)) {
            log.info("#UserAddressSnapshotServiceImpl.updateSnapshotAddressImgsV2# current address no snapshot code, skip");
            return;
        }
        UserAddressSnapshot userAddressSnapshot = userAddressSnapshotDao.selectBySnapshotCode(addressSnapshotCode);
        if (Objects.isNull(userAddressSnapshot)) {
            log.error("#AddressRiskControlConsumer.recvMessage V2# current address has no snapshot, addressSnapshotCode={}, skip", addressSnapshotCode);
            throw new BizRetryException("");
        }
        String extra = userAddress.getExtra();
        Map<String, Object> map = Jsons.readFromString(userAddressSnapshot.getExtra());
        List<Map<String, Object>> currentImgInDB = (List<Map<String, Object>>) map.get(CommonConstant.IMGS);
        if (!map.containsKey(CommonConstant.IMGS) || CollectionUtils.isEmpty(currentImgInDB)) {
            log.info("#AddressRiskControlConsumer.recvMessage V2# current address (addressId={}) has no imgs in db, skip", userAddressSnapshot.getAddressId());
            return;
        }
        userAddressSnapshotDao.updateExtraById(userAddressSnapshot.getId(), extra);
        deleteCache(addressSnapshotCode);
        log.info("#UserAddressSnapshotServiceImpl.updateSnapshotAddressImgsV2# finish");
    }

}
