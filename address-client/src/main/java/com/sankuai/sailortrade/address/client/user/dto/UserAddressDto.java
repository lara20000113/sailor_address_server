package com.sankuai.sailortrade.address.client.user.dto;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.meituan.servicecatalog.api.annotations.TypeDoc;
import lombok.Data;

import java.util.List;

/**
 * @author : panzm
 * Created on 2023/1/3
 */
@TypeDoc(
        description = "新增用户地址请求"
)
@Data
@ThriftStruct
public class UserAddressDto {

    @ThriftField(1)
    @FieldDoc(
            description = "地址Id",
            example = {}
    )
    private Long addressId;

    @ThriftField(2)
    @FieldDoc(
            description = "收货人名字",
            example = {}
    )
    private String name;

    @ThriftField(3)
    @FieldDoc(
            description = "收货人手机号",
            example = {}
    )
    private String phone;

    @ThriftField(4)
    @FieldDoc(
            description = "收货人手机号国际区号",
            example = {}
    )
    private String interCode;

    @ThriftField(5)
    @FieldDoc(
            description = "对用户的性别称呼 1-先生，2-女士",
            example = {}
    )
    private Byte genderId;

    @ThriftField(6)
    @FieldDoc(
            description = "门牌号",
            example = {}
    )
    @Deprecated
    private String houseNumber;

    @ThriftField(7)
    @FieldDoc(
            description = "POI点的名称",
            example = {}
    )
    private String addressName;

    @ThriftField(8)
    @FieldDoc(
            description = "POI点的位置",
            example = {}
    )
    private String addressLocation;

    @ThriftField(9)
    @FieldDoc(
            description = "POI点所属的行政区域和道路信息",
            example = {}
    )
    private List<AddressAdmin> addressAdminList;

    @ThriftField(10)
    @FieldDoc(
            description = "纬度。double值",
            example = {}
    )
    private String latitude;

    @ThriftField(11)
    @FieldDoc(
            description = "经度。double值",
            example = {}
    )
    private String longitude;

    /**
     * required 表示用户如何选择的地址;
     * 1:根据地址推荐POI选择 2:搜索栏根据关键字搜索选择
     **/
    @ThriftField(12)
    @FieldDoc(
            description = "0 （默认值。理论上不会传）11（只要进入从推荐地址选择页面，赋值）12（从 poi list 中选择的）15（在地图上钉的点选择的）",
            example = {}
    )
    private Integer addressSource;

    @ThriftField(13)
    @FieldDoc(
            description = "扩展字段，里面是json结构",
            example = {"{ \"scenes\":1,  // 0.首页 1. 我的地址管理页 2.提单页场景 " +
                    "\"addressMapSource\":\"gaode\"  //地址地图来源,地图api返回的source字段" +
                    "}"}
    )
    private String extra;

    @ThriftField(14)
    @FieldDoc(
            description = "是否可配送，即在配送范围",
            example = {}
    )
    private Integer deliveryStatus;

    @ThriftField(15)
    @FieldDoc(
            description = "地址最新时间：最近使用和编辑时间中的最新值",
            example = {}
    )
    private Long latestTime;

    @ThriftField(16)
    @FieldDoc(
            description = "单位号码/楼层",
            example = {}
    )
    private String unitNumber;

    @ThriftField(17)
    @FieldDoc(
            description = "期数/座数",
            example = {}
    )
    private String buildingNumber;


    @FieldDoc(
            description = "修改时间",
            example = {}
    )
    @ThriftField(18)
    private Long utime;

    @ThriftField(19)
    @FieldDoc(
            description = "收货人手机号 脱敏",
            example = {}
    )
    private String phoneToken;

    @ThriftField(20)
    @FieldDoc(
            description = "单位号码/楼层 脱敏",
            example = {}
    )
    private String unitNumberEncrypt;

    @ThriftField(21)
    @FieldDoc(
            description = "期数/座数 脱敏",
            example = {}
    )
    private String buildingNumberEncrypt;

    @ThriftField(22)
    @FieldDoc(
            description = "非结构化地址详情",
            example = {}
    )
    private String addressDetail;

    @ThriftField(23)
    @FieldDoc(
            description = "0-结构化地址 1-沙特非结构化地址",
            example = {}
    )
    private byte structType;

    @ThriftField(24)
    @FieldDoc(
            description = "地址region",
            example = {}
    )
    private String region;

    @ThriftField(25)
    @FieldDoc(
            description = "地址图片",
            example = {}
    )
    private List<String> imgs;

    @FieldDoc(
            description = "标签类型 1-家  2-公司 3-聚会 99-其他",
            example = {}
    )
    @ThriftField(26)
    private Integer labelType;

    @FieldDoc(
            description = "自定义标签名称-入参使用",
            example = {}
    )
    @ThriftField(27)
    private String customLabelName;

    @FieldDoc(
            description = "标签名-列表使用",
            example = {}
    )
    @ThriftField(28)
    private String labelName;

    @FieldDoc(
            description = "标签icon",
            example = {}
    )
    @ThriftField(29)
    private String labelIcon;

    @FieldDoc(
            description = "交易订单使用的extra字段",
            example = {}
    )
    @ThriftField(30)
    private String orderExtra;

    @FieldDoc(
            description = "快照记录code",
            example = {}
    )
    @ThriftField(31)
    private String addressSnapshotCode;

    @FieldDoc(
            description = "业务线code",
            example = {}
    )
    @ThriftField(32)
    private String bizLine;

    @FieldDoc(
            description = "用户类型 C B D端",
            example = {}
    )
    @ThriftField(33)
    private Byte customerType;

    @FieldDoc(
            description = "gcc+mega 新增结构化地址信息",
            example = {}
    )
    @ThriftField(34)
    private String detailsV2;

    @FieldDoc(
            description = "gcc+mega 新增结构化地址信息密文",
            example = {}
    )
    @ThriftField(35)
    private String detailsV2Encrypt;

    @FieldDoc(
            description = "用于展示的地址长文本",
            example = {}
    )
    @ThriftField(36)
    private String combinedAddressBrief;

    @FieldDoc(
            description = "用于展示的地址详细信息",
            example = {}
    )
    @ThriftField(37)
    private String combinedAddressDetail;
}
