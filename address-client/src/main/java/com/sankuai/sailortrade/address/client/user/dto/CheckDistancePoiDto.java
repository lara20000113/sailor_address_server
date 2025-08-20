package com.sankuai.sailortrade.address.client.user.dto;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

import java.util.List;

/**
 * @author : zzd
 * Created on 2023/7/31
 */
@TypeDoc(
        description = "校验后更新的poi对象"
)
@Data
@ThriftStruct
public class CheckDistancePoiDto {
    @ThriftField(1)
    @FieldDoc(
            description = "POI统一ID",
            example = {}
    )
    private String id;

    @ThriftField(2)
    @FieldDoc(
            description = "POI名称",
            example = {}
    )
    private String name;

    @ThriftField(3)
    @FieldDoc(
            description = "POI地址",
            example = {}
    )
    private String address;

    @ThriftField(4)
    @FieldDoc(
            description = "POI经纬度",
            example = {}
    )
    private String location;
    @ThriftField(5)
    @FieldDoc(
            description = "与用户当前位置的直线距离，单位：米",
            example = {}
    )
    private String distance;

    @ThriftField(6)
    @FieldDoc(
            description = "地图源, 例如here, google",
            example = {}
    )
    private String source;
    @ThriftField(7)
    @FieldDoc(
            description = "城市",
            example = {}
    )
    private String city;

    @ThriftField(8)
    @FieldDoc(
            description = "地区",
            example = {}
    )
    private String district;
    @ThriftField(9)
    @FieldDoc(
            description = "街道名称",
            example = {}
    )
    private String street;
    @ThriftField(10)
    @FieldDoc(
            description = "街道号",
            example = {}
    )
    private String streetNumber;
    @ThriftField(11)
    @FieldDoc(
            description = "建筑或建筑群",
            example = {}
    )
    private String premise;
    @ThriftField(12)
    @FieldDoc(
            description = "楼栋",
            example = {}
    )
    private String subPremise;
    @ThriftField(13)
    @FieldDoc(
            description = "省份名",
            example = {}
    )
    private String province;
    @ThriftField(14)
    @FieldDoc(
            description = "区与街道中间的行政区划",
            example = {"旺角"}
    )
    private String subDistrict;

}
