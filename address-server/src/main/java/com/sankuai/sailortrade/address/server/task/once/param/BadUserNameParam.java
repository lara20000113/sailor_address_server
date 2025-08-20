package com.sankuai.sailortrade.address.server.task.once.param;

import lombok.Data;
import java.util.List;


@Data
public class BadUserNameParam {
    private List<ParamItem> items;

    @Data
    public static class ParamItem {
        private Long id;
        private Long userId;
        private String beforeName;
        private String afterName;
    }
}


