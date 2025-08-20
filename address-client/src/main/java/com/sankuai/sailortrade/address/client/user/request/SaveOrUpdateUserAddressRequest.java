package com.sankuai.sailortrade.address.client.user.request;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import lombok.Data;

import java.util.Map;

/**
 * @author : panzm
 * Created on 2022/12/30
 */
@TypeDoc(
        description = "新增或更新用户地址请求"
)
@Data
@ThriftStruct
public class SaveOrUpdateUserAddressRequest {
    @FieldDoc(
            description = "操作类型 1.保存 2.更新",
            example = {}
    )
    @ThriftField(1)
    private Integer operateType;
    @FieldDoc(
            description = "用户地址",
            example = {}
    )
    @ThriftField(2)
    private UserAddressDto userAddress;

    @FieldDoc(
            description = "shopId非空时需要校验是否在此商家配送范围内",
            example = {}
    )
    @ThriftField(3)
    private Long shopId;

    @FieldDoc(
            description = "用户首页定位中的纬度。值为：实际值*1E6（10的6次方）。火星坐标系",
            example = {}
    )
    @ThriftField(4)
    private String userLatitude;

    @FieldDoc(
            description = "用户首页定位中的经度。值为：实际值*1E6（10的6次方）。火星坐标系。",
            example = {}
    )
    @ThriftField(5)
    private String userLongitude;

    @FieldDoc(
            description = "订单来源 不传或传0->主站；1->一口价专区 ",
            example = {}
    )
    @ThriftField(6)
    private Integer orderSource;
    @FieldDoc(
            description = "是否校验地址距离 1校验，0或null不校验 ",
            example = {}
    )
    @ThriftField(7)
    private Integer checkDistanceFlag;

    @FieldDoc(
            description = "结构化的地址大厦名称内容用户是否重新编辑过",
            example = {}
    )
    @ThriftField(8)
    private Boolean mansionChange;

    @FieldDoc(
            description = "场景 1-地址中心 2-提单页保存 10-提单页交付信息保存（备注）",
            example = {}
    )
    @ThriftField(9)
    private int saveScene;
    @FieldDoc(
            description = "业务线 KFOOD:keeta KEEMART:小象",
            example = {}
    )
    @ThriftField(10)
    private String bizLine;
    @FieldDoc(
            description = "订单页小象前置仓id",
            example = {}
    )
    @ThriftField(11)
    private Long poiId;
    @FieldDoc(
            description = "用户类型 C B D端",
            example = {}
    )
    @ThriftField(12)
    private Byte customerType;

    @FieldDoc(
            description = "lbs自动填充字段后用户是否手动修改，用于判断是否进行poi反查纠偏，修改value=1，空或者不变value=0",
            example = {}
    )
    @ThriftField(13)
    private Map<String, Integer> paramsChangedDic;
}
