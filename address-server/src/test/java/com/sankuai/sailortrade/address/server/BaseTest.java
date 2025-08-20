package com.sankuai.sailortrade.address.server;

import com.sankuai.sailor.delivery.mock.base.MockContext;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest(classes = {StartApp.class})
@ActiveProfiles("junit")
@RunWith(SpringRunner.class)
public abstract class BaseTest {
    @Before
    public void setup() {
        MockContext.initHolders();
    }


}
