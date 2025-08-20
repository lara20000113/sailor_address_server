package com.sankuai.sailortrade.address.server.service;

import com.dianping.rhino.threadpool.ThreadPool;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class AbstractSnapshotQuery<T, M> {

    private ThreadPool snapshotQueryThreadPool;

    public AbstractSnapshotQuery(ThreadPool snapshotQueryThreadPool) {
        this.snapshotQueryThreadPool = snapshotQueryThreadPool;
    }

    public M querySnapshot(T code) {
        Map<T, M> tmMap = querySnapshots(Collections.singletonList(code));
        return tmMap.get(code);
    }

    public Map<T, M> querySnapshots(List<T> codes) {
        if (CollectionUtils.isEmpty(codes)) {
            return Collections.emptyMap();
        }
        // 查squirrel
        Map<T, M> resultSq = queryFromSquirrel(codes);
        List<T> sqMissCodes = codes.stream().filter(x -> !resultSq.containsKey(x)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(sqMissCodes)) {
            // 异步请求cellar
            asyncQueryCellar(codes);
            monitor(codes.size(), 0, resultSq.size());
            return resultSq;
        }
        // 查cellar
        Map<T, M> resultCellar = queryFromCellar(sqMissCodes);
        List<T> cellarMissCodes = sqMissCodes.stream().filter(x -> !resultCellar.containsKey(x)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(cellarMissCodes)) {
            Map<T, M> tmMap = mergeResult(resultSq, resultCellar);
            // 异步刷sq，并更新cellar过期时间
            asyncUpdateCache(sqMissCodes, Collections.emptyList(), tmMap);
            monitor(codes.size(), 0, tmMap.size());
            return tmMap;
        }

        // 查db
        Map<T, M> resultDb = queryFromDb(cellarMissCodes);
        Map<T, M> resultMap = mergeResult(mergeResult(resultSq, resultCellar), resultDb);
        // 更新缓存
        asyncUpdateCache(sqMissCodes, cellarMissCodes, resultMap);
        monitor(codes.size(), cellarMissCodes.size(), resultMap.size());
        return resultMap;
    }

    private Map<T, M> mergeResult(Map<T, M> map1, Map<T, M> map2) {
        Map<T, M> mergedResult = new HashMap<>(map1);
        map2.forEach((key, value) -> mergedResult.merge(key, value, (value1, value2) -> value1));
        return mergedResult;
    }

    private void asyncUpdateCache(List<T> sqMissCodes, List<T> cellarCodes, Map<T,M> tmMap) {
        if (MapUtils.isEmpty(tmMap)) {
            return;
        }
        snapshotQueryThreadPool.execute(() -> updateCache(sqMissCodes, cellarCodes, tmMap));
    }

    private void updateCache(List<T> sqMissCodes, List<T> cellarMissCodes, Map<T, M> resultMap) {
        if (MapUtils.isEmpty(resultMap)) {
            return;
        }
        if (CollectionUtils.isNotEmpty(sqMissCodes)) {
            // 更新squirrel没有查到的
            List<M> sqUpdateSnapshotCaches = resultMap.entrySet().stream().filter(x -> sqMissCodes.contains(x.getKey())).map(Map.Entry::getValue).collect(Collectors.toList());
            updateSquirrel(sqUpdateSnapshotCaches);
        }
        if (CollectionUtils.isNotEmpty(cellarMissCodes) || CollectionUtils.isNotEmpty(sqMissCodes)) {
            // 更新cellar+squirrel没有查到的，存sq里面的可以在cellar查到
            List<M> cellarUpdateSnapshotCaches = resultMap.entrySet().stream()
                    .filter(x -> cellarMissCodes.contains(x.getKey()) || sqMissCodes.contains(x.getKey())).map(Map.Entry::getValue).collect(Collectors.toList());
            updateCellar(cellarUpdateSnapshotCaches);
        }
    }

    private void asyncQueryCellar(List<T> codes) {
        if (CollectionUtils.isEmpty(codes)) {
            return;
        }
        snapshotQueryThreadPool.execute(() -> simpleQueryFromCellar(codes));
    }

    protected abstract Map<T, M> queryFromSquirrel(List<T> codes);

    protected abstract Map<T, M> queryFromCellar(List<T> code);

    protected abstract Map<T, M> queryFromDb(List<T> codes);


    protected abstract void updateSquirrel(List<M> data);

    protected abstract void updateCellar(List<M> data);

    protected abstract void simpleQueryFromCellar(List<T> codes);

    protected abstract void monitor(int total, int cacheMissCnt, int resultCnt);

    protected void deleteCache(T code) {};
}
