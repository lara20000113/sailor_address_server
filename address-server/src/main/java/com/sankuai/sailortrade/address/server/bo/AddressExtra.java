package com.sankuai.sailortrade.address.server.bo;

import com.sankuai.sailortrade.address.server.enums.ImgItem;
import lombok.Data;

import java.util.List;

/**
 * 地址extra扩展字段
 * 目前改结构体使用场景：主要用来读取明确知道的字段的值
 *  不全：待前端收集整理
 */
@Data
public class AddressExtra {
    private Integer labelType;
    private String customLabelName;
    private List<ImgItem> imgs;
}
