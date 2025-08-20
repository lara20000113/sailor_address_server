package com.sankuai.sailortrade.address.server;

import com.dianping.rhino.spring.RhinoConfiguration;
import com.sankuai.sailortrade.address.server.constant.ThreadPoolConstant;
import com.sankuai.sailortrade.preheat.PreHeatClassUtils;
import com.sankuai.sailortrade.preheat.PreHeatUtils;
import com.sankuai.tsp.pecker.trace.infrastructure.config.PeckerTraceBeanAutoConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.transaction.annotation.EnableTransactionManagement;


@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
@EnableTransactionManagement
@ImportAutoConfiguration({PeckerTraceBeanAutoConfiguration.class})
@ComponentScan("com.sankuai.sailortrade.address")
@ImportResource("classpath:/applicationContext.xml")
@RhinoConfiguration
public class StartApp {
    private static final Logger log = LoggerFactory.getLogger(StartApp.class);

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(StartApp.class, args);

        try{
            PreHeatClassUtils.preHeat();
            PreHeatUtils.preHeat(context, ThreadPoolConstant.DEFAULT_THREAD_POOL);
        }catch (Exception e){
            log.error("StartApp.main preheat exception.", e);
        }

        log.info("服务启动成功！");
    }
}