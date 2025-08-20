package com.sankuai.sailortrade.address.server.bo;

import com.facebook.swift.codec.ThriftField;
import com.meituan.servicecatalog.api.annotations.FieldDoc;
import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import lombok.Data;

import java.util.List;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
@Data
public class UserAddressBo {
    private Long userId;

    private Long addressId;

    private String name;

    private String phone;
    private String interCode;

    private Byte genderId;

    private String houseNumber;

    private String unitNumber;
    private String buildingNumber;

    private String addressName;

    private String addressLocation;
    private List<AddressAdmin> addressAdminList;


    private String latitude;

    private String longitude;

    private Integer addressSource;

    private Long lastUseTime;

    private String extra;

    private Integer deliveryStatus;

    // private Double distance;

    private Long ctime;

    private Long utime;

    private String unitNumberEncrypt;

    private String buildingNumberEncrypt;

    private String phoneToken;

    private String addressDetail;

    private byte structType;

    private String region;

    private List<String> imgs;

    private Integer labelType;

    private String labelName;

    private String customLabelName;

    private String labelIcon;

    private String orderExtra;

    private String addressSnapshotCode;

    /**
     * 列名称：biz_line
     * 列说明：业务线code
     */
    private String bizLine;

    /**
     * 列名称：customer_type
     * 列说明：用户类型 C B D端
     */
    private Byte customerType;

    /**
     * 说明：gcc+mega 新增结构化地址信息
     */
    private String detailsV2;

    /**
     * 说明：gcc+mega 新增结构化地址信息
     */
    private String detailsV2Encrypt;

    /**
     * 说明：用于展示的地址长文本
     */
    private String combinedAddressBrief;

    /**
     * 说明：用于展示的地址详细信息
     */
    private String combinedAddressDetail;

    //返回 最近使用时间和最近编辑时间中最近的
    public Long getLatestTime() {
       return lastUseTime == null || lastUseTime.longValue() <  utime.longValue()? utime: lastUseTime;
    }
}
