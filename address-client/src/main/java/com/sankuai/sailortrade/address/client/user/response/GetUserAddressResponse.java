package com.sankuai.sailortrade.address.client.user.response;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/3
 */

@TypeDoc(
        description = "获取用户收货地址"
)
@Data
@ThriftStruct
public class GetUserAddressResponse {

    @ThriftField(1)
    private UserAddressDto userAddressDto;
}
