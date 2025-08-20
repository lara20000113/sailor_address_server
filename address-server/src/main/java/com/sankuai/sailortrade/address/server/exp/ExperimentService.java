//package com.sankuai.sailortrade.address.server.exp;
//
//import com.sankuai.meituan.waimai.dataops.exp.constants.SceneType;
//import com.sankuai.meituan.waimai.dataops.exp.experiment.ExpParam;
//import com.sankuai.meituan.waimai.dataops.exp.experiment.Experiment;
//import com.sankuai.meituan.waimai.dataops.exp.service.DataOpsExperimentManagerV2;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections.CollectionUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import scala.Option;
//
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
////@Component
//@Slf4j
//public class ExperimentService {
//    // 接入文档: https://km.sankuai.com/collabpage/1781326868#id-4.2%20%E6%B5%81%E9%87%8F%E5%8D%95%E5%B1%82%E5%AE%9E%E9%AA%8C
//
//    @Autowired
//    private DataOpsExperimentManagerV2 experimentManger;
//
//    /**
//     * 获取实验
//     */
//    public Optional<Experiment> getExperiment(String uuid, long cityId, Map<String, Object> extendParam, String sceneKey, String groupKey) {
//        ExpParam.ExpParamBuilder expParam = ExpParam.expParamBuilder().sceneKey(sceneKey)
//                .sceneType(SceneType.BACKEND_AB)
//                .uuid(uuid)
//                .cityId(cityId)
//                .extendParam(extendParam);
//        try {
//            List<Experiment> experiments = experimentManger.getExperiments(expParam.build());
//            if (CollectionUtils.isEmpty(experiments)) {
//                return Optional.empty();
//            }
//            return experiments.stream().filter(e -> e.getGroupKey().equalsIgnoreCase(groupKey)).findFirst();
//        }catch (Exception e) {
//            log.error("#ExperimentService.getExperiment failed", e);
//        }
//        return Optional.empty();
//    }
//}
