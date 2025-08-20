package com.sankuai.sailortrade.address.server.converter;

import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import com.sankuai.sailortrade.address.client.user.enums.ImgStatusEnum;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.AddressExtra;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.server.bo.UserAddressDetailsV2;
import com.sankuai.sailortrade.address.server.configuration.AddressSensitiveKmsConfig;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.constant.CommonConstant;
import com.sankuai.sailortrade.address.server.constant.UserAddressConstant;
import com.sankuai.sailortrade.address.server.enums.ImgItem;
import com.sankuai.sailortrade.address.server.enums.LabelEnum;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.service.impl.UserAddressSchemaServiceImpl;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.security.GeneralSecurityException;
import java.util.*;
import java.util.stream.Collectors;

import static com.sankuai.sailortrade.address.server.constant.UserAddressSchemaConstant.*;

/**
 * @author : panzm
 * Created on 2023/6/12
 */
@Component
public class ConverterHelper {
    private static AddressSensitiveKmsConfig addressSensitiveKms;
    private static UserAddressSchemaServiceImpl userAddressSchemaService;

    private static ConfigClient configClient;

    @Autowired
    public void setAddressSensitiveKms(AddressSensitiveKmsConfig addressSensitiveKms) {
        ConverterHelper.addressSensitiveKms = addressSensitiveKms;
    }

    @Autowired
    public void setUserAddressSchemaService(UserAddressSchemaServiceImpl userAddressSchemaService) {
        ConverterHelper.userAddressSchemaService = userAddressSchemaService;
    }

    @Autowired
    public void setConfigClient(ConfigClient configClient) {
        ConverterHelper.configClient = configClient;
    }

    // 将adminlist信息(即城市信息)放入extra字段，提单时直接使用extra字段
    public static String castExtra(UserAddressBo request) {
        Map<String, Object> extraInfos = new HashMap<>(Jsons.readFromString(request.getExtra()));
        if (CollectionUtils.isNotEmpty(request.getAddressAdminList())) {
            extraInfos.put("adminList", Jsons.writeToString(request.getAddressAdminList()));
            return Jsons.writeToString(extraInfos);
        }
        return request.getExtra();
    }

    public static UserAddressBo convertPo2Bo(UserAddress address, Map<Integer, String> labelType2Icon, List<String> blackImgUrls) {
        UserAddressBo userAddressBo = UserAddressConverter.INSTANCE.po2Bo(address);
        if(Objects.isNull(address)){
            return userAddressBo;
        }
        AddressExtra labelImgExtra = Optional.ofNullable(Jsons.parse(address.getExtra(), AddressExtra.class)).orElse(new AddressExtra());
        // 当前数据库中地址的图片信息
        List<ImgItem> currentImgs = CollectionUtils.isNotEmpty(labelImgExtra.getImgs()) ? labelImgExtra.getImgs() : Lists.newArrayList();
        if(CollectionUtils.isNotEmpty(currentImgs)) {
            List<String> showImgUrls = currentImgs.stream()
                    .filter(x -> !blackImgUrls.contains(x.getUrl()) && (ImgStatusEnum.WAITING_AUDIT.getCode().equals(x.getStatus()) || ImgStatusEnum.AUDIT_PASS.getCode().equals(x.getStatus())))
                    .map(ImgItem::getUrl).collect(Collectors.toList());
            userAddressBo.setImgs(showImgUrls);
        }
        Integer labelType = labelImgExtra.getLabelType();
        String labelName =  "";
        String labelIcon = "";
        if(Objects.nonNull(labelType) && labelType > 0) {
            labelName = buildLabelName(labelType, labelImgExtra.getCustomLabelName());
            labelIcon = labelType2Icon.get(labelType);
        }
        userAddressBo.setLabelType(labelType);
        userAddressBo.setLabelName(labelName);
        userAddressBo.setLabelIcon(labelIcon);
        userAddressBo.setCustomLabelName(labelImgExtra.getCustomLabelName());
        // 处理订单要使用的extra信息
        userAddressBo.setOrderExtra(buildOrderExtra(address.getExtra(), currentImgs, labelName, labelIcon, blackImgUrls, userAddressBo.getAddressAdminList()));

        return userAddressBo;
    }

    // 暂时只在gcc+mega结构化地址使用
    public static UserAddressBo convertPo2BoV2(UserAddress address, Integer labelIconVersion) throws GeneralSecurityException {
        UserAddressBo userAddressBo = UserAddressConverter.INSTANCE.po2Bo(address);
        if(Objects.isNull(address)){
            return userAddressBo;
        }
        List<String> blackImgUrls = configClient.getBlackImgUrls();
        AddressExtra labelImgExtra = Optional.ofNullable(Jsons.parse(address.getExtra(), AddressExtra.class)).orElse(new AddressExtra());
        // 当前数据库中地址的图片信息
        List<ImgItem> currentImgs = CollectionUtils.isNotEmpty(labelImgExtra.getImgs()) ? labelImgExtra.getImgs() : Lists.newArrayList();
        if(CollectionUtils.isNotEmpty(currentImgs)) {
            List<String> showImgUrls = currentImgs.stream()
                    .filter(x -> !blackImgUrls.contains(x.getUrl()) && (ImgStatusEnum.WAITING_AUDIT.getCode().equals(x.getStatus()) || ImgStatusEnum.AUDIT_PASS.getCode().equals(x.getStatus())))
                    .map(ImgItem::getUrl).collect(Collectors.toList());
            userAddressBo.setImgs(showImgUrls);
        }
        Integer labelType = labelImgExtra.getLabelType();
        String labelName =  "";
        String labelIcon = "";
        if(Objects.nonNull(labelType) && labelType > 0) {
            labelName = buildLabelName(labelType, labelImgExtra.getCustomLabelName());
            labelIcon = getLabelIcon(labelType,labelIconVersion);
        }
        userAddressBo.setLabelType(labelType);
        userAddressBo.setLabelName(labelName);
        userAddressBo.setLabelIcon(labelIcon);
        userAddressBo.setCustomLabelName(labelImgExtra.getCustomLabelName());
        // 处理订单要使用的extra信息
        userAddressBo.setOrderExtra(buildOrderExtra(address.getExtra(), currentImgs, labelName, labelIcon, blackImgUrls, userAddressBo.getAddressAdminList()));

        if (StringUtils.isNotBlank(address.getDetailsV2Encrypt())) {
            String detailsV2 = addressSensitiveKms.decryptUTF8String(AddressSensitiveKmsConfig.DETAILS_V2_KEY_NAME, address.getDetailsV2Encrypt());
            String combinedAddressBrief = userAddressSchemaService.formatAddress(UserAddressDetailsV2.fromJson(detailsV2), address.getRegion(), structTypeMap.get(address.getStructType()), COMBINED_ADDRESS_BRIEF_TEMPLATE, address.getExtra());
            String combinedAddressDetail = userAddressSchemaService.formatAddress(UserAddressDetailsV2.fromJson(detailsV2), address.getRegion(), structTypeMap.get(address.getStructType()), COMBINED_ADDRESS_DETAIL_TEMPLATE, null);
            userAddressBo.setDetailsV2(detailsV2);
            userAddressBo.setCombinedAddressBrief(combinedAddressBrief);
            userAddressBo.setCombinedAddressDetail(combinedAddressDetail);
        }
        return userAddressBo;
    }

    public static String getLabelIcon(Integer labelType, Integer labelIconVersion) {
        Map<Integer, String> labelType2Icon = configClient.getLabelType2Icon();
        if (labelIconVersion != null && labelIconVersion >= 1) {
            labelType2Icon = configClient.getLabelType2IconKeeta3_0();
            return labelType2Icon.get(labelType);
        }
        return labelType2Icon.get(labelType);
    }

    public static String buildOrderExtra(String extra, List<ImgItem> currentImgs, String labelName, String labelIcon, List<String> blackImgUrls, List<AddressAdmin> addressAdminList) {
        List<String> imgs = currentImgs.stream().filter(x -> !blackImgUrls.contains(x.getUrl()) && ImgStatusEnum.AUDIT_PASS.getCode().equals(x.getStatus())).map(ImgItem::getUrl).collect(Collectors.toList());
        Map<String, Object> map = new HashMap<>(Jsons.readFromString(extra));
        if(CollectionUtils.isNotEmpty(addressAdminList)) {
            map.put("adminList", Jsons.writeToString(addressAdminList));
        }
        map.remove(CommonConstant.LABEL_TYPE);
        map.remove(CommonConstant.CUSTOM_LABEL_NAME);
        // 将审核通过的图片信息塞到orderExtra
        map.put(CommonConstant.IMGS, imgs);
        map.put(CommonConstant.LABEL_NAME, labelName);
        map.put(CommonConstant.LABEL_ICON, labelIcon);
        return Jsons.writeToString(map);
    }

    public static String  buildLabelName(Integer labelType, String customLabelName) {
        String labelI18Key = UserAddressConstant.labelI18nKeyMap.get(labelType);
        if(StringUtils.isEmpty(labelI18Key)) {
            return null;
        }
        if(LabelEnum.OTHERS.getCode().equals(labelType) && StringUtils.isNotBlank(customLabelName)) {
            return customLabelName;
        }
        return I18nClientHolder.basicClient.getText(labelI18Key);
    }
}
