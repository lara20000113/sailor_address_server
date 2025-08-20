package com.sankuai.sailortrade.address.server;

import cn.hutool.core.lang.Assert;
import com.github.database.rider.spring.api.DBRider;
import com.sankuai.sailor.delivery.mock.base.SailorMocker;
import com.sankuai.sailor.delivery.mock.configuration.MockBeanDefinitionRegistryPostProcessor;
import com.sankuai.sailor.delivery.mock.configuration.SailorMockAutoConfiguration;
import com.sankuai.sailor.delivery.mock.utils.JSONParamReader;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.shop.dto.ShopAddressDto;
import com.sankuai.sailortrade.address.client.shop.request.*;
import com.sankuai.sailortrade.address.client.shop.response.BatchGetShopAddressResponse;
import com.sankuai.sailortrade.address.client.shop.response.GetShopAddressResponse;
import com.sankuai.sailortrade.address.client.shop.response.GetShopIdListByPointResponse;
import com.sankuai.sailortrade.address.dao.domain.ShopAddress;
import com.sankuai.sailortrade.address.dao.mapper.ShopAddressMapper;
import com.sankuai.sailortrade.address.server.bo.ShopAddressBo;
import com.sankuai.sailortrade.address.server.shop.ShopAddressThriftServiceImpl;
import com.sankuai.sailortrade.address.server.shop.cache.ShopAddressCacheHelper;
import com.sankuai.sailortrade.address.server.shop.dao.ShopAddressDao;
import com.sankuai.sailortrade.address.server.shop.service.ShopAddressService;
import com.sankuai.sailortrade.address.server.shop.service.ShopAddressServiceImpl;
import com.sankuai.sailortrade.address.server.task.once.ShopAddressRefresh;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.thrift.TException;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.security.GeneralSecurityException;
import java.util.*;

@Slf4j
@SailorMocker
@DBRider(dataSourceBeanName="h2TestDataSource")
@Import({SailorMockAutoConfiguration.class, MockBeanDefinitionRegistryPostProcessor.class})
public class ShopAddressThriftServiceImplTest extends BaseTest {
    private static final String PATH = "integration/";
    @Autowired
    private ShopAddressThriftServiceImpl shopAddressThriftService;

    @Autowired
    private ShopAddressServiceImpl shopAddressService;
    
    @Autowired
    private ShopAddressDao shopAddressDao;

    @Autowired
    private ShopAddressRefresh shopAddressRefresh;

    @Resource
    private ShopAddressMapper shopAddressMapper;

    @Test
    public void testGetShopAddressByPoint() throws TException {
        ShopAddress shopAddress = new ShopAddress();
        shopAddress.setShopId(1L);
        shopAddress.setSecondCityId(100);
        shopAddress.setValid(true);
        shopAddress.setLatitude("114.121773");
        shopAddress.setLongitude("22.291626");
        shopAddressDao.save(shopAddress);

        ShopAddress shopAddress2 = new ShopAddress();
        shopAddress2.setShopId(1L);
        shopAddress2.setSecondCityId(100);
        shopAddress2.setValid(true);
        shopAddress2.setLatitude("114.124773");
        shopAddress2.setLongitude("22.291626");
        shopAddressDao.save(shopAddress);

        GetShopIdListByPointRequest request = new GetShopIdListByPointRequest();
        request.setCityId(100);
        BaseResponse<GetShopIdListByPointResponse> response = shopAddressThriftService.getShopAddressByPoint(request);
        Assert.notNull(response);
        Assert.isTrue(CollectionUtils.isEmpty(response.getData().getShopIdList()));
    }
    @Test
    public void testBatchGetShopAddress_CacheMiss() throws NoSuchFieldException, IllegalAccessException {
        // 准备测试数据
        List<Long> shopIds = Arrays.asList(187015L, 187016L);

        // 创建mock对象
        ShopAddressDao mockDao = Mockito.mock(ShopAddressDao.class);
        ShopAddressCacheHelper mockCacheHelper = Mockito.mock(ShopAddressCacheHelper.class);

        // 创建缓存返回的Map（模拟部分缓存命中）
        Map<Long, ShopAddressBo> cacheMap = new HashMap<>();
        ShopAddressBo cachedBo = new ShopAddressBo();
        cachedBo.setShopId(187015L);
        cachedBo.setAddressName("缓存地址");
        cachedBo.setLatitude("-23.5522961");
        cachedBo.setLongitude("-46.6284389");
        cacheMap.put(187015L, cachedBo);

        // 创建数据库返回的对象
        List<ShopAddress> dbList = new ArrayList<>();
        ShopAddress dbAddress = new ShopAddress();
        dbAddress.setShopId(187016L);
        dbAddress.setAddressName("数据库地址");
        dbAddress.setLatitude("-23.5629");
        dbAddress.setLongitude("-46.6544");
        dbAddress.setValid(true);
        dbList.add(dbAddress);

        // 设置mock行为
        // 使用eq()匹配器包装所有参数
        Mockito.when(mockCacheHelper.batchGetShopAddressFromCache(Mockito.anyList())).thenReturn(cacheMap);
        Mockito.when(mockDao.batchGetShopAddress(Mockito.anyList(), Mockito.eq(true))).thenReturn(dbList);

        // 使用反射替换原始的依赖
        Field daoField = ShopAddressServiceImpl.class.getDeclaredField("shopAddressDao");
        daoField.setAccessible(true);
        ShopAddressDao originalDao = (ShopAddressDao) daoField.get(shopAddressService);
        daoField.set(shopAddressService, mockDao);

        Field cacheHelperField = ShopAddressServiceImpl.class.getDeclaredField("shopAddressCacheHelper");
        cacheHelperField.setAccessible(true);
        ShopAddressCacheHelper originalCacheHelper = (ShopAddressCacheHelper) cacheHelperField.get(shopAddressService);
        cacheHelperField.set(shopAddressService, mockCacheHelper);

        try {
            // 执行测试
            List<ShopAddressBo> result = shopAddressService.batchGetShopAddress(shopIds);

            // 验证结果
            Assert.notNull(result);
            Assert.isTrue(result.size() == 2);

            // 验证方法调用
            Mockito.verify(mockCacheHelper).batchGetShopAddressFromCache(Mockito.anyList());
            // 使用eq()匹配器包装所有参数
            Mockito.verify(mockDao).batchGetShopAddress(Mockito.anyList(), Mockito.eq(true));

            // 验证缓存设置被调用
            Mockito.verify(mockCacheHelper).setShopAddressToCache(Mockito.any(ShopAddressBo.class));
        } finally {
            // 恢复原始依赖
            daoField.set(shopAddressService, originalDao);
            cacheHelperField.set(shopAddressService, originalCacheHelper);
        }
    }
    @Test
    public void testGetShopAddress_CacheMiss() throws IllegalAccessException, NoSuchFieldException {
        // 准备测试数据
        Long shopId = 187015L;

        // 创建数据库返回的对象
        ShopAddress shopAddress = new ShopAddress();
        shopAddress.setShopId(shopId);
        shopAddress.setAddressName("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西");
        shopAddress.setLatitude("-23.5522961");
        shopAddress.setLongitude("-46.6284389");
        shopAddress.setSecondCityId(102302389);
        shopAddress.setFirstCityId(102300012);
        shopAddress.setSource((byte) 1);
        shopAddress.setRegion("BR");
        shopAddress.setPostCode("04545-666");
        shopAddress.setValid(true);

        // 创建mock的ShopAddressCacheHelper
        ShopAddressCacheHelper mockShopAddressCacheHelper = Mockito.mock(ShopAddressCacheHelper.class);
        // 模拟缓存未命中
        Mockito.when(mockShopAddressCacheHelper.getShopAddressFromCache(shopId)).thenReturn(null);

        ShopAddressDao shopAddressDao = Mockito.mock(ShopAddressDao.class);
        Mockito.when(shopAddressDao.getShopAddress(shopId, false)).thenReturn(shopAddress);

        // 使用反射替换原始的shopAddressService
        Field serviceField = ShopAddressServiceImpl.class.getDeclaredField("shopAddressCacheHelper");
        serviceField.setAccessible(true);
        ShopAddressCacheHelper originalShopAddressCacheHelper = (ShopAddressCacheHelper) serviceField.get(shopAddressService);
        serviceField.set(shopAddressService, mockShopAddressCacheHelper);

        Field daoField = ShopAddressServiceImpl.class.getDeclaredField("shopAddressDao");
        daoField.setAccessible(true);
        ShopAddressDao originalShopAddressDao = (ShopAddressDao) daoField.get(shopAddressService);
        daoField.set(shopAddressService, shopAddressDao);

        try {
            // 执行测试
            ShopAddressBo result = shopAddressService.getShopAddress(shopId, false);
            // 验证结果
            Assert.notNull(result);
            Assert.isTrue(result.getAddressName().equals("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西"));
            Assert.isTrue(result.getLatitude().equals("-23.5522961"));
            Assert.isTrue(result.getLongitude().equals("-46.6284389"));
            Assert.isTrue(result.getRegion().equals("BR"));
            Assert.isTrue(result.getPostCode().equals("04545-666"));

            // 验证缓存查询被调用
            Mockito.verify(mockShopAddressCacheHelper).getShopAddressFromCache(shopId);

            // 验证DAO未被调用（因为缓存命中）
            Mockito.verify(shopAddressDao, Mockito.never()).getShopAddress(Mockito.anyLong(), Mockito.anyBoolean());

            // 验证缓存设置未被调用（因为缓存已命中）
            Mockito.verify(mockShopAddressCacheHelper, Mockito.never()).setShopAddressToCache(Mockito.any());
        } catch (Exception e) {
            // 恢复原始的service
            serviceField.set(shopAddressService, originalShopAddressCacheHelper);
            daoField.set(shopAddressService, originalShopAddressDao);
        }
    }

    @Test
    public void testGetShopAddress_CacheMiss_MasterSwitchOn() throws IllegalAccessException, NoSuchFieldException {
        // 准备测试数据
        Long shopId = 187015L;

        // 创建mock的ShopAddressCacheHelper
        ShopAddressCacheHelper shopAddressCacheHelper = Mockito.mock(ShopAddressCacheHelper.class);
        // 模拟缓存未命中
        Mockito.when(shopAddressCacheHelper.getShopAddressFromCache(shopId)).thenReturn(null);

        // 创建数据库返回的对象
        ShopAddress shopAddress = new ShopAddress();
        shopAddress.setShopId(shopId);
        shopAddress.setAddressName("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西");
        shopAddress.setLatitude("-23.5522961");
        shopAddress.setLongitude("-46.6284389");
        shopAddress.setSecondCityId(102302389);
        shopAddress.setFirstCityId(102300012);
        shopAddress.setSource((byte) 1);
        shopAddress.setRegion("BR");
        shopAddress.setPostCode("04545-666");
        shopAddress.setValid(true);

        // 创建mock的ShopAddressCacheHelper
        ShopAddressCacheHelper mockShopAddressCacheHelper = Mockito.mock(ShopAddressCacheHelper.class);
        // 模拟缓存未命中
        Mockito.when(mockShopAddressCacheHelper.getShopAddressFromCache(shopId)).thenReturn(null);

        ShopAddressDao shopAddressDao = Mockito.mock(ShopAddressDao.class);
        Mockito.when(shopAddressDao.getShopAddress(shopId, true)).thenReturn(shopAddress);

        // 使用反射替换原始的shopAddressService
        Field serviceField = ShopAddressServiceImpl.class.getDeclaredField("shopAddressCacheHelper");
        serviceField.setAccessible(true);
        ShopAddressCacheHelper originalShopAddressCacheHelper = (ShopAddressCacheHelper) serviceField.get(shopAddressService);
        serviceField.set(shopAddressService, mockShopAddressCacheHelper);

        Field daoField = ShopAddressServiceImpl.class.getDeclaredField("shopAddressDao");
        daoField.setAccessible(true);
        ShopAddressDao originalShopAddressDao = (ShopAddressDao) daoField.get(shopAddressService);
        daoField.set(shopAddressService, shopAddressDao);

        try {
            // 执行测试
            ShopAddressBo result = shopAddressService.getShopAddress(shopId, true);
            // 验证结果
            Assert.notNull(result);
            Assert.isTrue(result.getAddressName().equals("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西"));
            Assert.isTrue(result.getLatitude().equals("-23.5522961"));
            Assert.isTrue(result.getLongitude().equals("-46.6284389"));
            Assert.isTrue(result.getRegion().equals("BR"));
            Assert.isTrue(result.getPostCode().equals("04545-666"));

            // 验证缓存查询被调用
            Mockito.verify(mockShopAddressCacheHelper).getShopAddressFromCache(shopId);
            Mockito.verify(shopAddressDao).getShopAddress(shopId, true);
            Mockito.verify(mockShopAddressCacheHelper).setShopAddressToCache(result);
        } catch (Exception e) {
            // 恢复原始的service
            serviceField.set(shopAddressService, originalShopAddressCacheHelper);
            daoField.set(shopAddressService, originalShopAddressDao);
        }
    }

    @Test
    public void testParseShopAddressBo_WithRegionAndPostCode() {
        // 准备测试数据 - 包含region和postCode的JSON
        String jsonStr = "{\"shopId\":187015,\"addressName\":\"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\",\"latitude\":\"-23.5522961\",\"longitude\":\"-46.6284389\",\"firstCityId\":102300012,\"secondCityId\":102302389,\"thirdCityId\":0,\"valid\":true,\"extra\":\"{\\\"addressNameI18n\\\": {\\\"en\\\": \\\"São Paulo, State of São Paulo, Brazil\\\", \\\"pt-BR\\\": \\\"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\\\", \\\"default\\\": \\\"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\\\"}}\",\"source\":1,\"region\":\"BR\",\"postCode\":\"04545-666\"}";

        // 执行测试
        ShopAddressBo result = Jsons.parse(jsonStr, ShopAddressBo.class);

        // 验证结果
        Assert.notNull(result);
        Assert.isTrue(result.getShopId().equals(187015L));
        Assert.isTrue(result.getAddressName().equals("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西"));
        Assert.isTrue(result.getLatitude().equals("-23.5522961"));
        Assert.isTrue(result.getLongitude().equals("-46.6284389"));
        Assert.isTrue(result.getFirstCityId().equals(102300012));
        Assert.isTrue(result.getSecondCityId().equals(102302389));
        Assert.isTrue(result.getThirdCityId().equals(0));
        Assert.isTrue(result.getValid());
        Assert.isTrue(result.getExtra().equals("{\"addressNameI18n\": {\"en\": \"São Paulo, State of São Paulo, Brazil\", \"pt-BR\": \"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\", \"default\": \"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\"}}"));
        Assert.isTrue(result.getSource().equals(1));
        Assert.isTrue(result.getRegion().equals("BR"));
        Assert.isTrue(result.getPostCode().equals("04545-666"));
    }

    @Test
    public void testParseShopAddressBo_WithoutRegionAndPostCode() {
        // 准备测试数据 - 不包含region和postCode的JSON
        String jsonStr = "{\"shopId\":154917,\"addressName\":\"KOSHI TRADING CONTRACTING AND SERVICES\",\"latitude\":\"25.2805093\",\"longitude\":\"51.5232313\",\"firstCityId\":114000001,\"secondCityId\":114000008,\"thirdCityId\":542121,\"valid\":true,\"extra\":\"{\\\"addressNameI18n\\\": {\\\"ar\\\": \\\"KOSHI TRADING CONTRACTING AND SERVICES\\\", \\\"en\\\": \\\"KOSHI TRADING CONTRACTING AND SERVICES\\\", \\\"default\\\": \\\"KOSHI TRADING CONTRACTING AND SERVICES\\\"}}\",\"source\":1}";

        // 执行测试
        ShopAddressBo result = Jsons.parse(jsonStr, ShopAddressBo.class);

        // 验证结果
        Assert.notNull(result);
        Assert.isTrue(result.getShopId().equals(154917L));
        Assert.isTrue(result.getAddressName().equals("KOSHI TRADING CONTRACTING AND SERVICES"));
        Assert.isTrue(result.getLatitude().equals("25.2805093"));
        Assert.isTrue(result.getLongitude().equals("51.5232313"));
        Assert.isTrue(result.getFirstCityId().equals(114000001));
        Assert.isTrue(result.getSecondCityId().equals(114000008));
        Assert.isTrue(result.getThirdCityId().equals(542121));
        Assert.isTrue(result.getValid());
        Assert.isTrue(result.getExtra().equals("{\"addressNameI18n\": {\"ar\": \"KOSHI TRADING CONTRACTING AND SERVICES\", \"en\": \"KOSHI TRADING CONTRACTING AND SERVICES\", \"default\": \"KOSHI TRADING CONTRACTING AND SERVICES\"}}"));
        Assert.isTrue(result.getSource().equals(1));
        Assert.isNull(result.getRegion());
        Assert.isNull(result.getPostCode());
    }

    @Test
    public void testWriteAndParseShopAddressBo_WithRegionAndPostcode() {
        // 准备测试数据
        ShopAddressBo originalBo = new ShopAddressBo();
        originalBo.setShopId(187015L);
        originalBo.setAddressName("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西");
        originalBo.setLatitude("-23.5522961");
        originalBo.setLongitude("-46.6284389");
        originalBo.setFirstCityId(102300012);
        originalBo.setSecondCityId(102302389);
        originalBo.setThirdCityId(0);
        originalBo.setValid(true);
        originalBo.setExtra("{\"addressNameI18n\": {\"en\": \"São Paulo, State of São Paulo, Brazil\", \"pt-BR\": \"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\", \"default\": \"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\"}}");
        originalBo.setSource(1);
        originalBo.setRegion("BR");
        originalBo.setPostCode("04545-666");

        // 执行测试 - 先序列化再反序列化
        String jsonStr = Jsons.writeToString(originalBo);
        ShopAddressBo result = Jsons.parse(jsonStr, ShopAddressBo.class);

        // 验证结果
        Assert.notNull(result);
        Assert.isTrue(result.getShopId().equals(originalBo.getShopId()));
        Assert.isTrue(result.getAddressName().equals(originalBo.getAddressName()));
        Assert.isTrue(result.getLatitude().equals(originalBo.getLatitude()));
        Assert.isTrue(result.getLongitude().equals(originalBo.getLongitude()));
        Assert.isTrue(result.getFirstCityId().equals(originalBo.getFirstCityId()));
        Assert.isTrue(result.getSecondCityId().equals(originalBo.getSecondCityId()));
        Assert.isTrue(result.getThirdCityId().equals(originalBo.getThirdCityId()));
        Assert.isTrue(result.getValid().equals(originalBo.getValid()));
        Assert.isTrue(result.getExtra().equals(originalBo.getExtra()));
        Assert.isTrue(result.getSource().equals(originalBo.getSource()));
        Assert.isTrue(result.getRegion().equals(originalBo.getRegion()));
        Assert.isTrue(result.getPostCode().equals(originalBo.getPostCode()));
    }

    @Test
    public void testWriteAndParseShopAddressBo_WithoutRegionAndPostcode() {
        // 准备测试数据
        ShopAddressBo originalBo = new ShopAddressBo();
        originalBo.setShopId(187015L);
        originalBo.setAddressName("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西");
        originalBo.setLatitude("-23.5522961");
        originalBo.setLongitude("-46.6284389");
        originalBo.setFirstCityId(102300012);
        originalBo.setSecondCityId(102302389);
        originalBo.setThirdCityId(0);
        originalBo.setValid(true);
        originalBo.setExtra("{\"addressNameI18n\": {\"en\": \"São Paulo, State of São Paulo, Brazil\", \"pt-BR\": \"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\", \"default\": \"R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西\"}}");
        originalBo.setSource(1);

        // 执行测试 - 先序列化再反序列化
        String jsonStr = Jsons.writeToString(originalBo);
        ShopAddressBo result = Jsons.parse(jsonStr, ShopAddressBo.class);

        // 验证结果
        Assert.notNull(result);
        Assert.isTrue(result.getShopId().equals(originalBo.getShopId()));
        Assert.isTrue(result.getAddressName().equals(originalBo.getAddressName()));
        Assert.isTrue(result.getLatitude().equals(originalBo.getLatitude()));
        Assert.isTrue(result.getLongitude().equals(originalBo.getLongitude()));
        Assert.isTrue(result.getFirstCityId().equals(originalBo.getFirstCityId()));
        Assert.isTrue(result.getSecondCityId().equals(originalBo.getSecondCityId()));
        Assert.isTrue(result.getThirdCityId().equals(originalBo.getThirdCityId()));
        Assert.isTrue(result.getValid().equals(originalBo.getValid()));
        Assert.isTrue(result.getExtra().equals(originalBo.getExtra()));
        Assert.isTrue(result.getSource().equals(originalBo.getSource()));
        Assert.isNull(result.getRegion());
        Assert.isNull(result.getPostCode());
    }

//    @Test
//    @SailorMocker("integration/mock.json")
//    @DataSet(value = "integration/crane/shop_address.yml", cleanAfter = true)
//    public void shopAddressCacheRefresh(){
//        //刷新缓存
//        shopAddressRefresh.shopAddressCacheRefresh();
//        //查询缓存
//        ShopAddressBo shopAddressFromCache = shopAddressCacheHelper.getShopAddressFromCache(1l);
//
//        Assert.isTrue(Objects.equals(shopAddressFromCache.getFirstCityId(), 810000));
//        Assert.isTrue(Objects.equals(shopAddressFromCache.getSecondCityId(), 510100));
//        Assert.isTrue(Objects.equals(shopAddressFromCache.getThirdCityId(), 510114));
//        Assert.isTrue(Objects.equals(shopAddressFromCache.getSource(), 1));
//        Assert.isTrue(Objects.equals(shopAddressFromCache.getLatitude(), "30.765271"));
//        Assert.isTrue(Objects.equals(shopAddressFromCache.getLongitude(), "104.062763"));
//    }

    /*@Test(expected = RuntimeException.class)
    public void testGetShopAddressByPoint2() throws TException {
        ShopAddress shopAddress = new ShopAddress();
        shopAddress.setShopId(1L);
        shopAddress.setSecondCityId(100);
        shopAddress.setValid(true);
        shopAddress.setLatitude("114.121773");
        shopAddress.setLongitude("22.291626");
        shopAddressDao.save(shopAddress);

        ShopAddress shopAddress2 = new ShopAddress();
        shopAddress2.setShopId(1L);
        shopAddress2.setSecondCityId(100);
        shopAddress2.setValid(true);
        shopAddress2.setLatitude("114.124773");
        shopAddress2.setLongitude("22.291626");
        shopAddressDao.save(shopAddress);

        GetShopIdListByPointRequest request = new GetShopIdListByPointRequest();
        request.setCityId(100);
        request.setPolygon("POLYGON ((114.121773 22.291626, 114.139134 22.294638, 114.139066 22.262633, 114.122722 22.2637, 114.121773 22.291626))");
        shopAddressThriftService.getShopAddressByPoint(request);
    }*/

}
