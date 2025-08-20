package com.sankuai.sailortrade.address.server.service.mafka;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service("riskControlProducer")
@Primary
public class MockRiskControlProducer extends MockMafkaProducer {
}
