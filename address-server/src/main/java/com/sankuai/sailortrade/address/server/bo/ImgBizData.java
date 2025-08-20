package com.sankuai.sailortrade.address.server.bo;

import lombok.Data;

import java.util.List;

@Data
public class ImgBizData {
    private Long addressId;
    private List<String> imgs;
    private String region;
    private String addressSnapshotCode;
}
