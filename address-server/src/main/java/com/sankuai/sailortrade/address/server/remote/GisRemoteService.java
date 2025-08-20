package com.sankuai.sailortrade.address.server.remote;

import com.google.common.collect.Maps;
import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftClientProxy;
import com.sankuai.sailorcrm.gis.client.thrift.service.WmOpenCityService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class GisRemoteService {

    @ThriftClientProxy(remoteAppKey = "${i18n_appkey_com_sankuai_sailorcrm_gis}", remoteServerPort = 8411)
    private WmOpenCityService wmOpenCityService;


    public Map<Integer, List<Integer>> getFirstCityId(List<Integer> secondCityIds){
        try {
            Map<Integer, List<Integer>> firstCityMap = wmOpenCityService.getParentCityIds(secondCityIds);
            log.info("#GisRemoteService.getFirstCityId#resultMap:{}", firstCityMap);
            return firstCityMap;
        } catch (Exception e){
            log.error("#GisRemoteService.getFirstCityId#error", e);
            throw new RuntimeException(e);
        }
    }

}
