//package com.sankuai.sailortrade.address.server.configuration;
//import com.sankuai.meituan.i18n.utils.AppKeyUtils;
//
//import com.dianping.lion.Environment;
//import com.meituan.mafka.client.bean.MafkaConsumer;
//import com.sankuai.sailortrade.address.server.mq.OrderEventConsumer;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import javax.annotation.Resource;
//
///**
// * @author : panzm
// * Created on 2023/2/22
// */
//@Configuration
//public class MafkaConsumerConfig {
//    @Resource
//    private OrderEventConsumer orderEventConsumer;
//
////    @Resource
////    private SensitiveDataFixEventConsumer sensitiveDataFixEventConsumer;
//
//    private static final String NAMESPACE_OFFLINE = "waimai";
//    private static final String APP_KEY = AppKeyUtils.getFromApplicationYml("i18n_appkey_com_sankuai_sailortrade_address_server");
//
//    private static final String ORDER_EVENT_NAMESPACE_ONLINE = AppKeyUtils.getFromApplicationYml("i18n_appkey_com_sankuai_mafka_castle_waimaihk");
//    //订单状态消息mq配置
//    private static final String ORDER_EVENT_TOPIC = "sailor_trade_order_status_eu";
//    private static final String ORDER_EVENT_CONSUMER_GROUP = "address_group_eu";
//
//    @Bean(destroyMethod = "close", initMethod = "start", name = "orderEventConsumerListener")
//    public MafkaConsumer initConsumer() {
//        MafkaConsumer consumer = new MafkaConsumer();
//        consumer.setListener(orderEventConsumer);
//        consumer.setNamespace(Environment.isOfflineEnv() ? NAMESPACE_OFFLINE : ORDER_EVENT_NAMESPACE_ONLINE);
//        consumer.setAppkey(APP_KEY);
//        consumer.setGroup(ORDER_EVENT_CONSUMER_GROUP);
//        consumer.setTopic(ORDER_EVENT_TOPIC);
//        consumer.setClassName("java.lang.String");
//        return consumer;
//    }
//
//}
