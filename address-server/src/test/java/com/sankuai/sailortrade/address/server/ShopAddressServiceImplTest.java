package com.sankuai.sailortrade.address.server;

import cn.hutool.core.lang.Assert;
import com.sankuai.sailortrade.address.dao.domain.ShopAddress;
import com.sankuai.sailortrade.address.server.bo.ShopAddressBo;
import com.sankuai.sailortrade.address.server.converter.ShopAddressConverter;
import com.sankuai.sailortrade.address.server.shop.ShopAddressThriftServiceImpl;
import com.sankuai.sailortrade.address.server.shop.cache.ShopAddressCacheHelper;
import com.sankuai.sailortrade.address.server.shop.dao.ShopAddressDao;
import com.sankuai.sailortrade.address.server.shop.service.ShopAddressServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ShopAddressServiceImplTest {

    @Mock
    private ShopAddressDao shopAddressDao;

    @Mock
    private ShopAddressCacheHelper shopAddressCacheHelper;

    private ShopAddressServiceImpl shopAddressService;
    private ShopAddressThriftServiceImpl shopAddressThriftService;

    @Before
    public void setUp() {
        shopAddressService = new ShopAddressServiceImpl();
        ReflectionTestUtils.setField(shopAddressService, "shopAddressDao", shopAddressDao);
        ReflectionTestUtils.setField(shopAddressService, "shopAddressCacheHelper", shopAddressCacheHelper);

        shopAddressThriftService = new ShopAddressThriftServiceImpl();
        ReflectionTestUtils.setField(shopAddressThriftService, "shopAddressService", shopAddressService);
    }

    @Test
    public void testSaveOrUpdateShopAddress_Insert() {
        // 准备测试数据
        Long shopId = 187015L;
        ShopAddressBo shopAddressBo = createTestShopAddressBo(shopId);

        // 模拟数据库中不存在该记录
        when(shopAddressDao.getShopAddress(shopId, true)).thenReturn(null);

        // 执行测试
        boolean result = shopAddressService.saveOrUpdateShopAddress(shopAddressBo);

        // 验证结果
        assertTrue(result);
        verify(shopAddressDao).save(any(ShopAddress.class));
        verify(shopAddressCacheHelper).deleteShopAddressCache(shopId);
    }

    @Test
    public void testSaveOrUpdateShopAddress_Update() {
        // 准备测试数据
        Long shopId = 187015L;
        ShopAddressBo shopAddressBo = createTestShopAddressBo(shopId);
        ShopAddress existingShopAddress = createTestShopAddress(shopId);

        // 模拟数据库中已存在该记录
        when(shopAddressDao.getShopAddress(shopId, true)).thenReturn(existingShopAddress);

        // 执行测试
        boolean result = shopAddressService.saveOrUpdateShopAddress(shopAddressBo);

        // 验证结果
        assertTrue(result);
        verify(shopAddressDao).update(any(ShopAddress.class));
        verify(shopAddressCacheHelper).deleteShopAddressCache(shopId);
    }

    @Test
    public void testBatchGetShopAddress_CacheHit() {
        // 准备测试数据
        List<Long> shopIds = Arrays.asList(187015L, 187016L);
        Map<Long, ShopAddressBo> expectedBoMap = createTestShopAddressBoMap(shopIds);

        // 模拟缓存命中
        when(shopAddressCacheHelper.batchGetShopAddressFromCache(anyList())).thenReturn(expectedBoMap);

        // 执行测试
        List<ShopAddressBo> result = shopAddressService.batchGetShopAddress(shopIds);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("BR", result.get(0).getRegion());
        assertEquals("04545-666", result.get(0).getPostCode());
        verify(shopAddressCacheHelper).batchGetShopAddressFromCache(anyList());
        verify(shopAddressDao, never()).batchGetShopAddress(anyList(), anyBoolean());
    }

    @Test
    public void testGetShopAddress_CacheHit() {
        // 准备测试数据
        Long shopId = 187015L;
        ShopAddressBo cachedBo = createTestShopAddressBo(shopId);

        // 模拟缓存命中
        when(shopAddressCacheHelper.getShopAddressFromCache(shopId)).thenReturn(cachedBo);

        // 执行测试
        ShopAddressBo result = shopAddressService.getShopAddress(shopId, false);

        // 验证结果
        assertNotNull(result);
        assertEquals("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西", result.getAddressName());
        assertEquals("BR", result.getRegion());
        assertEquals("04545-666", result.getPostCode());
        verify(shopAddressCacheHelper).getShopAddressFromCache(shopId);
        verify(shopAddressDao, never()).getShopAddress(anyLong(), anyBoolean());
    }

    @Test
    public void testGetShopAddress_CacheHit_ForceMaster() {
        // 准备测试数据
        Long shopId = 187015L;
        ShopAddressBo cachedBo = createTestShopAddressBo(shopId);

        // 模拟缓存命中
        when(shopAddressCacheHelper.getShopAddressFromCache(shopId)).thenReturn(cachedBo);

        // 执行测试
        ShopAddressBo result = shopAddressService.getShopAddress(shopId, true);

        // 验证结果
        assertNotNull(result);
        assertEquals("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西", result.getAddressName());
        assertEquals("BR", result.getRegion());
        assertEquals("04545-666", result.getPostCode());
        verify(shopAddressCacheHelper).getShopAddressFromCache(shopId);
        verify(shopAddressDao, never()).getShopAddress(anyLong(), anyBoolean());
    }

    @Test
    public void testGetShopAddress_NullResult() {
        Long shopId = 187015L;
        // 模拟缓存没命中
        when(shopAddressCacheHelper.getShopAddressFromCache(shopId)).thenReturn(null);
        when(shopAddressDao.getShopAddress(shopId, true)).thenReturn(null);

        // 执行测试
        ShopAddressBo result = shopAddressService.getShopAddress(shopId, false);

        // 验证结果
        assertNull(result);
        verify(shopAddressCacheHelper).getShopAddressFromCache(anyLong());
        verify(shopAddressDao).getShopAddress(anyLong(), anyBoolean());
    }


    // 辅助方法 - 创建测试数据
    private ShopAddressBo createTestShopAddressBo(Long shopId) {
        ShopAddressBo bo = new ShopAddressBo();
        bo.setShopId(shopId);
        bo.setAddressName("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西");
        bo.setLatitude("-23.5522961");
        bo.setLongitude("-46.6284389");
        bo.setSecondCityId(102302389);
        bo.setFirstCityId(102300012);
        bo.setSource(1);
        bo.setRegion("BR");
        bo.setPostCode("04545-666");
        bo.setValid(true);
        return bo;
    }

    private ShopAddress createTestShopAddress(Long shopId) {
        ShopAddress address = new ShopAddress();
        address.setShopId(shopId);
        address.setAddressName("R. Tabatinguera, 470 - Histórico de, São Paulo - SP, 01020-000巴西");
        address.setLatitude("-23.5522961");
        address.setLongitude("-46.6284389");
        address.setSecondCityId(102302389);
        address.setFirstCityId(102300012);
        address.setSource((byte)1);
        address.setRegion("BR");
        address.setPostCode("04545-666");
        address.setValid(true);
        return address;
    }

    private Map<Long, ShopAddressBo> createTestShopAddressBoMap(List<Long> shopIds) {
        Map<Long, ShopAddressBo> map = new HashMap<>();
        for (Long shopId : shopIds) {
            map.put(shopId, createTestShopAddressBo(shopId));
        }
        return map;
    }
}