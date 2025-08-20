package com.sankuai.sailortrade.address.client.user.response;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/30
 */
@Data
@ThriftStruct
public class JudgeServiceAreaResponse {

    @ThriftField(1)
    private Boolean inServiceArea;
}
