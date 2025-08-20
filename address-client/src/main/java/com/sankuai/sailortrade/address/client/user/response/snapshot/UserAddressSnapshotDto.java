package com.sankuai.sailortrade.address.client.user.response.snapshot;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import lombok.Data;

import java.util.List;

@Data
@ThriftStruct
public class UserAddressSnapshotDto {

    @ThriftField(1)
    @FieldDoc(
            description = "主键id",
            example = {}
    )
    private Long id;

    @ThriftField(2)
    @FieldDoc(
            description = "代码生成的快照表唯一id",
            example = {}
    )
    private String addressSnapshotCode;

    @ThriftField(3)
    @FieldDoc(
            description = "地址Id",
            example = {}
    )
    private Long addressId;

    @ThriftField(4)
    @FieldDoc(
            description = "纬度",
            example = {}
    )
    private String latitude;

    @ThriftField(5)
    @FieldDoc(
            description = "经度",
            example = {}
    )
    private String longitude;

    @ThriftField(6)
    @FieldDoc(
            description = "区号",
            example = {}
    )
    private String interCode;

    @ThriftField(7)
    @FieldDoc(
            description = "联系方式",
            example = {}
    )
    private String phone;

    @ThriftField(8)
    @FieldDoc(
            description = "addressName",
            example = {}
    )
    private String addressName;

    @ThriftField(9)
    @FieldDoc(
            description = "addressLocation",
            example = {}
    )
    private String addressLocation;

    @ThriftField(10)
    @FieldDoc(
            description = "单元",
            example = {}
    )
    private String unitNumber;

    @ThriftField(11)
    @FieldDoc(
            description = "楼栋号",
            example = {}
    )
    private String buildingNumber;

    @ThriftField(12)
    @FieldDoc(
            description = "非结构化地址详情",
            example = {}
    )
    private String addressDetail;

    @ThriftField(13)
    @FieldDoc(
            description = "结构化类型",
            example = {}
    )
    private Byte structType;

    @ThriftField(14)
    @FieldDoc(
            description = "userId",
            example = {}
    )
    private Long userId;

    @ThriftField(15)
    @FieldDoc(
            description = "收货人",
            example = {}
    )
    private String name;

    @ThriftField(16)
    @FieldDoc(
            description = "houseNumber",
            example = {}
    )
    private String houseNumber;

    @ThriftField(17)
    @FieldDoc(
            description = "ctime",
            example = {}
    )
    private Long ctime;

    @ThriftField(18)
    @FieldDoc(
            description = "utime",
            example = {}
    )
    private Long utime;

    @ThriftField(19)
    @FieldDoc(
            description = "international",
            example = {}
    )
    private String international;

    @ThriftField(20)
    @FieldDoc(
            description = "extra",
            example = {}
    )
    private String extra;

    @ThriftField(21)
    @FieldDoc(
            description = "交易订单-orderExtra",
            example = {}
    )
    private String orderExtra;

    @ThriftField(22)
    @FieldDoc(
            description = "addressAdminList",
            example = {}
    )
    private List<AddressAdmin> addressAdminList;

    @ThriftField(23)
    @FieldDoc(
            description = "业务线code",
            example = {}
    )
    private String bizLine;

    @ThriftField(24)
    @FieldDoc(
            description = "用户类型 C B D端",
            example = {}
    )
    private Byte customerType;
    @FieldDoc(
            description = "gcc+mega 新增结构化地址信息",
            example = {}
    )
    @ThriftField(25)
    private String detailsV2;

    @FieldDoc(
            description = "地址region",
            example = {}
    )
    @ThriftField(26)
    private String region;

    @FieldDoc(
            description = "用于展示的地址长文本",
            example = {}
    )
    @ThriftField(27)
    private String combinedAddressBrief;

    @FieldDoc(
            description = "用于展示的地址详细信息",
            example = {}
    )
    @ThriftField(28)
    private String combinedAddressDetail;
}
