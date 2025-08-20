package com.sankuai.sailortrade.address.client.user.response;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.user.dto.CheckDistancePoiDto;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2022/12/30
 */

@TypeDoc(
        description = "新增用户收货地址"
)
@Data
@ThriftStruct
public class SaveOrUpdateUserAddressResponse {
    @FieldDoc(
            description = "地址id",
            example = {}
    )
    @ThriftField(1)
    private String addressId;
    @FieldDoc(
            description = "地址信息",
            example = {}
    )
    @ThriftField(2)
    private UserAddressDto userAddress;
    @FieldDoc(
            description = "校验更新后的poi信息",
            example = {}
    )
    @ThriftField(3)
    private CheckDistancePoiDto checkDistancePoiDto;
    @FieldDoc(
            description = "前端校验弹窗标题",
            example = {}
    )
    @ThriftField(4)
    private String popTitle;
    @FieldDoc(
            description = "识别地址提示",
            example = {}
    )
    @ThriftField(5)
    private String recognizePrompt;
}
