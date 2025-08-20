package com.sankuai.sailortrade.address.client.user.response;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author : panzm
 * Created on 2023/1/3
 */

@TypeDoc(
        description = "新增用户收货地址"
)
@Data
@ThriftStruct
public class GetAllAddressInUserResponse {

    @ThriftField(1)
    private List<UserAddressDto> userAddressDtos;

    @ThriftField(2)
    private Boolean upperLimit;

    @FieldDoc(
            description = "扩展字段"
    )
    @ThriftField(3)
    private Map<String,String> extra;

}
