package com.sankuai.sailortrade.address.client.user.response.snapshot;

import com.facebook.swift.codec.ThriftField;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import lombok.Data;

@Data
public class SnapshotDto {
    @ThriftField(1)
    @FieldDoc(
            description = "代码生成的快照表唯一id",
            example = {}
    )
    private String addressSnapshotCode;

    @ThriftField(2)
    @FieldDoc(
            description = "联系方式",
            example = {}
    )
    private String phone;

    @ThriftField(3)
    @FieldDoc(
            description = "addressLocation",
            example = {}
    )
    private String addressLocation;

    @ThriftField(4)
    @FieldDoc(
            description = "单元",
            example = {}
    )
    private String unitNumber;

    @ThriftField(5)
    @FieldDoc(
            description = "楼栋号",
            example = {}
    )
    private String buildingNumber;

    @ThriftField(6)
    @FieldDoc(
            description = "非结构化地址详情",
            example = {}
    )
    private String addressDetail;

    @ThriftField(7)
    @FieldDoc(
            description = "gcc+mega 新增结构化地址信息",
            example = {}
    )
    private String detailsV2;

    @FieldDoc(
            description = "用于展示的地址长文本",
            example = {}
    )
    @ThriftField(8)
    private String combinedAddressBrief;

    @FieldDoc(
            description = "用于展示的地址详细信息",
            example = {}
    )
    @ThriftField(9)
    private String combinedAddressDetail;
}
