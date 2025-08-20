package com.sankuai.sailortrade.address.server.service.impl;

//import com.sankuai.meituan.waimai.dataops.exp.experiment.ExpParam;
//import com.sankuai.meituan.waimai.dataops.exp.experiment.Experiment;
//import com.sankuai.meituan.waimai.dataops.exp.service.DataOpsExperimentManagerV2;
//import com.sankuai.sailortrade.address.server.exp.ExperimentService;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Optional;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//
//public class ExperimentServiceTest {
//
//    @InjectMocks
//    private ExperimentService experimentService;
//
//    @Mock
//    private DataOpsExperimentManagerV2 experimentManager;
//
//    @Before
//    public void setUp() {
//        MockitoAnnotations.initMocks(this);
//    }
//
//
//    @Test
//    public void testGetExperimentWhenExperimentListIsEmpty() throws Throwable {
//        String uuid = "0000000000000CE16F6A";
//        long cityId = 1L;
//        Map<String, Object> extendParam = new HashMap<>();
//        String sceneKey = "testSceneKey";
//        String groupKey = "testGroupKey";
//        when(experimentManager.getExperiments(any(ExpParam.class))).thenReturn(Arrays.asList());
//
//        Optional<Experiment> result = experimentService.getExperiment(uuid, cityId, extendParam, sceneKey, groupKey);
//
//        Assert.assertFalse(result.isPresent());
//    }
//
//    @Test
//    public void testGetExperimentWhenMatchingExperimentExists() throws Throwable {
//        String uuid = "0000000000000CE16F6A";
//        long cityId = 1L;
//        Map<String, Object> extendParam = new HashMap<>();
//        String sceneKey = "testSceneKey";
//        String groupKey = "testGroupKey";
//        Experiment experiment = new Experiment();
//        experiment.setGroupKey(groupKey);
//        when(experimentManager.getExperiments(any(ExpParam.class))).thenReturn(Arrays.asList(experiment));
//
//        Optional<Experiment> result = experimentService.getExperiment(uuid, cityId, extendParam, sceneKey, groupKey);
//
//        Assert.assertTrue(result.isPresent());
//        Assert.assertEquals(groupKey, result.get().getGroupKey());
//    }
//
//
//    /**
//     * 测试getExperiment方法，当抛出异常时返回Optional.empty()
//     */
//    @Test
//    public void testGetExperimentWhenExceptionIsThrown() throws Throwable {
//        String uuid = "0000000000000CE16F6A";
//        long cityId = 1L;
//        Map<String, Object> extendParam = new HashMap<>();
//        String sceneKey = "testSceneKey";
//        String groupKey = "testGroupKey";
//        when(experimentManager.getExperiments(any(ExpParam.class))).thenThrow(new RuntimeException());
//
//        Optional<Experiment> result = experimentService.getExperiment(uuid, cityId, extendParam, sceneKey, groupKey);
//
//        Assert.assertFalse(result.isPresent());
//    }
//}
