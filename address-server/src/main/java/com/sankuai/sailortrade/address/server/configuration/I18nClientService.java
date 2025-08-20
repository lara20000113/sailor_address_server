package com.sankuai.sailortrade.address.server.configuration;

import com.sankuai.sailortrade.address.server.enums.I18nEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class I18nClientService {

    public String getI18nValue(String i18nKey) {
        return I18nClientHolder.basicClient.getText(i18nKey);
    }

}
