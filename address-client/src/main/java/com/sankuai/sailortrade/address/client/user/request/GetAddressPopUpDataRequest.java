package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@TypeDoc(
        description = "删除用户收货地址"
)
@Data
@ThriftStruct
public class GetAddressPopUpDataRequest {
    @ThriftField(1)
    @FieldDoc(
            description = "什么场景下获取地址弹窗 1.首次登录/注册后进入 2.用户定位POI超出服务范围 3.正常场景打开app 4.用户点击地址栏",
            example = {}
    )
    private Integer scene;

    @FieldDoc(
            description = "用户首页定位中的纬度。值为：实际值*1E6（10的6次方）。火星坐标系",
            example = {}
    )
    @ThriftField(2)
    private String userLatitude;

    @FieldDoc(
            description = "用户首页定位中的经度。值为：实际值*1E6（10的6次方）。火星坐标系。",
            example = {}
    )
    @ThriftField(3)
    private String userLongitude;

    @FieldDoc(
            description = "客户端是否有上一次选择的地址或POI",
            example = {}
    )
    @ThriftField(4)
    private Boolean clientLastChoose;

    @FieldDoc(
            description = "是否开启定位",
            example = {}
    )
    @ThriftField(5)
    private Boolean openLocation;

    @FieldDoc(
            description = "是否使用新icon，keeta3.0",
            example = {}
    )
    @ThriftField(6)
    private Integer labelIconVersion;
}
