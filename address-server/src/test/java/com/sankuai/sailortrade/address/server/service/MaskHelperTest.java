//package com.sankuai.sailortrade.address.server.service;
//
//import com.sankuai.inf.kms.pangolin.api.mask.Mask;
//import com.sankuai.inf.kms.pangolin.api.mask.MaskConfig;
//import com.sankuai.inf.kms.pangolin.api.mask.MaskFactory;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//
//public class MaskHelperTest {
//
//
//    Mask instance = MaskFactory.getDynamicMask("ksa");
//
//    @Before
//    public void setUp() {
//        MaskConfig.init();
//    }
//
//    @Test
//    public void testPhone() {
//        Assert.assertEquals("966-51*****78", instance.maskMobile("966-511234578"));
//        Assert.assertEquals("966_51*****78", instance.maskMobile("966_511234578"));
//        Assert.assertEquals("+966_51*****78", instance.maskMobile("+966_511234578"));
//        Assert.assertEquals("+966-51*****78", instance.maskMobile("+966-511234578"));
//        Assert.assertEquals("+966-51*******78", instance.maskMobile("+966-51111234578"));
//        Assert.assertEquals("+1-51*******78", instance.maskMobile("+1-51111234578"));
//        Assert.assertEquals("+12-51*******78", instance.maskMobile("+12-51111234578"));
//        Assert.assertEquals("*****4578", instance.maskMobile("511234578"));
//    }
//
//    @Test
//    public void testAddress() {
//
//        String s = instance.maskAddress("12栋");
//        System.out.println(s);
//    }
//
//}