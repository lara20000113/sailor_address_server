package com.sankuai.sailortrade.address.client.user.response;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.user.dto.AddressPopUpChoice;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import lombok.Data;

import java.util.List;

/**
 * @author : panzm
 * Created on 2023/1/6
 */
@TypeDoc(
        description = "删除用户收货地址"
)
@Data
@ThriftStruct
public class GetAddressPopUpDataResponse {
    @ThriftField(1)
    private String title;
    @ThriftField(2)
    private String subTitle;
    @ThriftField(3)
    private List<AddressPopUpChoice> choices;
    @ThriftField(4)
    private List<UserAddressDto> addressDtos;
    @ThriftField(5)
    private Boolean showPopUp2Style;
    @ThriftField(6)
    private Boolean upperLimit;

}
