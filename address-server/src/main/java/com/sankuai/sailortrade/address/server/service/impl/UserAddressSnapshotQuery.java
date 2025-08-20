package com.sankuai.sailortrade.address.server.service.impl;

import com.dianping.squirrel.client.StoreKey;
import com.sankuai.sailortrade.address.client.user.response.snapshot.SnapshotDto;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.server.cache.AddressSquirrelClient;
import com.sankuai.sailortrade.address.server.cache.AddressTairClient;
import com.sankuai.sailortrade.address.server.constant.ThreadPoolConstant;
import com.sankuai.sailortrade.address.server.converter.UserAddressSnapshotConvert;
import com.sankuai.sailortrade.address.server.dao.UserAddressSnapshotDao;
import com.sankuai.sailortrade.address.server.dto.UserAddressSnapshotCacheDTO;
import com.sankuai.sailortrade.address.server.enums.TokenPlainType;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.remote.TokenRemoteService;
import com.sankuai.sailortrade.address.server.service.AbstractSnapshotQuery;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import com.taobao.tair3.client.TairClient;
import com.taobao.tair3.client.util.ByteArray;
import com.taobao.tair3.client.util.HessianSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@Slf4j
public class UserAddressSnapshotQuery extends AbstractSnapshotQuery<String, UserAddressSnapshotCacheDTO> {

    @Autowired
    private AddressSquirrelClient addressSquirrelClient;

    @Autowired
    private AddressTairClient addressTairClient;

    @Autowired
    private UserAddressSnapshotDao userAddressSnapshotDao;

    @Autowired
    private TokenRemoteService tokenRemoteService;

    @Autowired
    private ConfigClient configClient;

    @Autowired
    private UserAddressSnapshotConvert addressSnapshotConverter;

    private static String USER_ADDRESS_SNAPSHOT_CATEGORY = "sailor_user_address_snapshot";

    public UserAddressSnapshotQuery() {
        super(ThreadPoolConstant.USER_ADDRESS_SNAPSHOT_THREAD_POOL);
    }

    @Override
    protected Map<String, UserAddressSnapshotCacheDTO> queryFromSquirrel(List<String> addressSnapshotCodes) {
        if (CollectionUtils.isEmpty(addressSnapshotCodes) || !configClient.isQuerySqSwitch()) {
            return Collections.emptyMap();
        }
        try {
            List<StoreKey> storeKeys = addressSnapshotCodes.stream().map(code -> new StoreKey(USER_ADDRESS_SNAPSHOT_CATEGORY, code)).collect(Collectors.toList());
            Map<StoreKey, String> cacheResult = addressSquirrelClient.multiGet(storeKeys);

            if (MapUtils.isEmpty(cacheResult)) {
                return Collections.emptyMap();
            }
            Map<String, UserAddressSnapshotCacheDTO> resultMap = new HashMap<>();
            cacheResult.forEach((k, v) -> {
                UserAddressSnapshotCacheDTO itemCacheDTO = Jsons.parse(v, UserAddressSnapshotCacheDTO.class);
                if (itemCacheDTO == null) {
                    return;
                }
                resultMap.put(itemCacheDTO.getAddressSnapshotCode(), itemCacheDTO);
            });
            return resultMap;
        } catch (Exception e) {
            log.error("#UserAddressSnapshotCacheHelper.batchGetSnapshotFromCache#degrade query cellar, addressSnapshotCodes:{}", addressSnapshotCodes, e);
            return Collections.emptyMap();
        }
    }

    @Override
    protected Map<String, UserAddressSnapshotCacheDTO> queryFromCellar(List<String> addressSnapshotCodes) {
        if (CollectionUtils.isEmpty(addressSnapshotCodes) || !configClient.isQueryCellarSwitch()) {
            return Collections.emptyMap();
        }
        try {
            TairClient.TairOption tairOption = new TairClient.TairOption(configClient.getSnapshotCacheTimeout(), (short) 0, configClient.getSnapshotCellarExpireTime());
            Map<String, byte[]> byteArrayMap = addressTairClient.mgetRawBytesFromTair(addressSnapshotCodes, configClient.getSnapshotCellarArea(), tairOption);
            Map<String, UserAddressSnapshotCacheDTO> map = new HashMap<>();
            for (Map.Entry<String, byte[]> entry : byteArrayMap.entrySet()) {
                map.put(entry.getKey(), HessianSerializer.deserialize(entry.getValue()));
            }
            return map;
        } catch (Exception e) {
            log.error("#UserAddressSnapshotCacheHelper.batchGetSnapshotFromCellar#error, addressSnapshotCodes:{}", addressSnapshotCodes, e);
            return Collections.emptyMap();
        }
    }

    @Override
    protected Map<String, UserAddressSnapshotCacheDTO> queryFromDb(List<String> addressSnapshotCodes) {
        if (CollectionUtils.isEmpty(addressSnapshotCodes)) {
            return Collections.emptyMap();
        }
        List<UserAddressSnapshot> userAddressSnapshots = userAddressSnapshotDao.selectBySnapshotCodes(addressSnapshotCodes);
        List<UserAddressSnapshotCacheDTO> cacheDtoInDb = userAddressSnapshots.stream().map(addressSnapshotConverter::transSnapshotToCache).collect(Collectors.toList());
        return cacheDtoInDb.stream().collect(Collectors.toMap(UserAddressSnapshotCacheDTO::getAddressSnapshotCode, Function.identity(), (x, y) -> x));
    }


    protected Map<String, SnapshotDto> queryFromTokenService(List<String> addressSnapshotCodes) {
        if (CollectionUtils.isEmpty(addressSnapshotCodes)) {
            return Collections.emptyMap();
        }
        List<String> tokenData = tokenRemoteService.batchFetchData(addressSnapshotCodes, TokenPlainType.ADDRESS);
        List<SnapshotDto> cacheDTOList = new ArrayList<>();
        for (String token : tokenData) {
            SnapshotDto cacheDTO = Jsons.parse(token, SnapshotDto.class);
            cacheDTOList.add(cacheDTO);
        }
        return cacheDTOList.stream().collect(Collectors.toMap(SnapshotDto::getAddressSnapshotCode, Function.identity(), (x, y) -> x));
    }

    @Override
    protected void updateSquirrel(List<UserAddressSnapshotCacheDTO> cahceDtos) {
        if (CollectionUtils.isEmpty(cahceDtos)) {
            return;
        }
        try {
            Map<StoreKey, String> cacheMap = new HashMap<>();
            cahceDtos.forEach(cacheDTO -> {
                StoreKey storeKey = new StoreKey(USER_ADDRESS_SNAPSHOT_CATEGORY, cacheDTO.getAddressSnapshotCode());
                cacheMap.put(storeKey, Jsons.writeToString(cacheDTO));
            });
            addressSquirrelClient.multiSet(cacheMap, configClient.getSnapshotSquirrelExpireTime());
        } catch (Exception e) {
            log.error("#UserAddressSnapshotCacheHelper.mSetCache# error, cahceDtos:{}", cahceDtos, e);
        }
    }

    @Override
    protected void updateCellar(List<UserAddressSnapshotCacheDTO> cahceDtos) {
        if (CollectionUtils.isEmpty(cahceDtos)) {
            return;
        }
        try {
            TairClient.TairOption tairOption = new TairClient.TairOption(configClient.getSnapshotCacheTimeout(), (short) 0, configClient.getSnapshotCellarExpireTime());

            Map<ByteArray, byte[]> kv = new HashMap<>();
            cahceDtos.forEach(cacheDTO -> {
                ByteArray key = null;
                try {
                    key = new ByteArray(HessianSerializer.serialize(cacheDTO.getAddressSnapshotCode()));
                    byte[] value = HessianSerializer.serialize(cacheDTO);
                    kv.put(key, value);
                } catch (IOException e) {
                    log.error("#UserAddressSnapshotCacheHelper.setSnapshotToCellar#serialize exception, cacheDTO:{}", cacheDTO);
                }
            });
            addressTairClient.batchPut(configClient.getSnapshotCellarArea(), kv, tairOption);
        } catch (Exception e) {
            log.error("#UserAddressSnapshotCacheHelper.setSnapshotToCellar#error, cahceDtos:{}", cahceDtos, e);
        }
    }

    @Override
    protected void simpleQueryFromCellar(List<String> codes) {
        if (CollectionUtils.isEmpty(codes) || !configClient.isQueryCellarSwitch()) {
            return;
        }
        TairClient.TairOption tairOption = new TairClient.TairOption(configClient.getSnapshotCacheTimeout(), (short) 0, configClient.getSnapshotCellarExpireTime());
        List<byte[]> bytes = new ArrayList<>();
        codes.forEach(code -> {
            try {
                bytes.add(HessianSerializer.serialize(code));
            } catch (IOException e) {
                log.error("#UserAddressSnapshotQuery.setSnapshotToCellar#error, code:{}", code, e);
            }
        });
        addressTairClient.batGetCount(configClient.getSnapshotCellarArea(), bytes, tairOption);
    }

    @Override
    protected void monitor(int total, int cacheMissCnt, int resultCnt) {
        CatUtils.batchLogEvent("query_user_address_snapshot", "cache_ration", total, cacheMissCnt);
        if (resultCnt == 0) {
            CatUtils.logEvent("query_user_address_snapshot", "result_empty");
        }
    }

    @Override
    protected void deleteCache(String code) {
        try {
            addressSquirrelClient.delete(new StoreKey(USER_ADDRESS_SNAPSHOT_CATEGORY, code));
            TairClient.TairOption tairOption = new TairClient.TairOption(configClient.getSnapshotCacheTimeout(), (short) 0, configClient.getSnapshotCellarExpireTime());
            addressTairClient.delete(configClient.getSnapshotCellarArea(), HessianSerializer.serialize(code), tairOption);
        } catch (Exception e) {
            log.error("#UserAddressSnapshotQuery.deleteCache#error, code:{}", code, e);
        }
    }
}
