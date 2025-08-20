package com.sankuai.sailortrade.address.server.mafka.producer;

import com.alibaba.fastjson.JSON;
import com.meituan.mafka.client.producer.AsyncProducerResult;
import com.meituan.mafka.client.producer.FutureCallback;
import com.meituan.mafka.client.producer.IProducerProcessor;
import com.sankuai.meituan.canyin.risk.virbius.thrift.vo.content.review.WaimaiRiskParams;
import com.sankuai.meituan.canyin.risk.virbius.thrift.vo.content.review.image.ImageAuditInfo;
import com.sankuai.meituan.canyin.risk.virbius.thrift.vo.content.review.image.RiskContentReviewImageParams;
import com.sankuai.sailortrade.address.client.user.enums.ImgStatusEnum;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import com.sankuai.sailortrade.address.client.user.response.SaveOrUpdateUserAddressResponse;
import com.sankuai.sailortrade.address.server.bo.ImgBizData;
import com.sankuai.sailortrade.address.server.bo.AddressExtra;
import com.sankuai.sailortrade.address.server.enums.ImgItem;
import com.sankuai.sailortrade.address.server.utils.DateTimeUtil;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import com.sankuai.sailortrade.common.component.param.ApiCommonParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.ADDRESS_IMAGE_DATA_SOURCE;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.ADDRESS_IMAGE_TYPE;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.APP_KEY;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.AUDIT_MODE;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.IMG_BUSINESS_TYPE;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.RISK_CONTENT_PARAMS_SOURCE;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.SENDER_ROLE;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.SERVICE_LINE;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.TEMPLATE_ID;
import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.USER_IP;

@Slf4j
@Service
public class AddressRiskControlProducer {

    @Resource
    private IProducerProcessor riskControlProducer;

    public void sendMessage(SaveOrUpdateUserAddressResponse response, long userId, ApiCommonParam commonParam, List<String> requestImgs, String addressSnapshotCode) {
        try {
            // 本次提交场景没有图片，无需送审
            if (CollectionUtils.isEmpty(requestImgs)) {
                log.info("#RiskControlProducer.sendMessage# requestImgs emtpy");
                return;
            }
            List<String> waitingAuditImgs = getWaitingAuditImgs(requestImgs, response.getUserAddress());
            if (CollectionUtils.isEmpty(waitingAuditImgs)) {
                log.info("#RiskControlProducer.sendMessage# waitingAuditImgs is empty");
                return;
            }
            RiskContentReviewImageParams param = buildRiskParams(response, userId, waitingAuditImgs, commonParam, addressSnapshotCode);
            param.setAuditInfo(buildAuditInfo(waitingAuditImgs));
            String msgBody = Jsons.writeToString(param);
            riskControlProducer.sendAsyncMessage(msgBody, new FutureCallback() {
                @Override
                public void onSuccess(AsyncProducerResult asyncProducerResult) {
                    log.info("#RiskControlProducer.sendMessage#onSuccess,msg={}, result={}", msgBody, JSON.toJSONString(asyncProducerResult));
                }
                @Override
                public void onFailure(Throwable throwable) {
                    log.error("#RiskControlProducer.sendMessage#onFailure,msg={},", msgBody, throwable);
                }
            });
        } catch (Exception e) {
            log.info("#RiskControlProducer.sendMessage#exception, response:{}", response, e);
        }
    }

    private RiskContentReviewImageParams buildRiskParams(SaveOrUpdateUserAddressResponse response, long userId, List<String> waitingAuditImgs, ApiCommonParam commonParam, String addressSnapshotCode) {
        UserAddressDto userAddress = response.getUserAddress();
        RiskContentReviewImageParams param = new RiskContentReviewImageParams();
        param.setTemplateId(TEMPLATE_ID);
        param.setType(ADDRESS_IMAGE_TYPE);
        param.setDataSource(ADDRESS_IMAGE_DATA_SOURCE);
        param.setUserId(userId);
        param.setSource(RISK_CONTENT_PARAMS_SOURCE);
        param.setDatetime(DateTimeUtil.formatDateTimeToDateString(LocalDateTime.now()));
        param.setTransid(String.valueOf(System.currentTimeMillis()));
        param.setBizId(userAddress.getAddressId());
        param.setUserIP(USER_IP);
        param.setBizData(buildBizData(userAddress.getAddressId(), waitingAuditImgs, userAddress.getRegion(), addressSnapshotCode));
        param.setBusinessType(IMG_BUSINESS_TYPE);
        param.setLocale(commonParam.getLocale());
        param.setRegion(userAddress.getRegion());
        param.setWaimaiRiskParams(buildWaimaiRiskParam(userId));
        return param;
    }

    private String buildBizData(long addressId, List<String> imgs, String region, String addressSnapshotCode) {
        ImgBizData bizData = new ImgBizData();
        bizData.setImgs(imgs);
        bizData.setAddressId(addressId);
        bizData.setRegion(region);
        bizData.setAddressSnapshotCode(addressSnapshotCode);
        return Jsons.writeToString(bizData);
    }


    private List<String> getWaitingAuditImgs(List<String> requestImgs, UserAddressDto userAddress) {
        if(CollectionUtils.isEmpty(requestImgs)) {
            return Collections.emptyList();
        }
        AddressExtra labelImgExtra = Optional.ofNullable(Jsons.parse(userAddress.getExtra(), AddressExtra.class)).orElse(new AddressExtra());
        List<ImgItem> imgInfoListDB = labelImgExtra.getImgs();
        if(CollectionUtils.isEmpty(imgInfoListDB)) {
            return requestImgs;
        }
        // 不需要审核的图片
        List<String> notWaitingImgs = imgInfoListDB.stream().filter(x -> !ImgStatusEnum.WAITING_AUDIT.getCode().equals(x.getStatus()))
                .map(ImgItem::getUrl).collect(Collectors.toList());
        // 实际要送审的图片
        requestImgs.removeAll(notWaitingImgs);
        return requestImgs;
    }

    private List<ImageAuditInfo> buildAuditInfo(List<String> imgs) {
        if (CollectionUtils.isEmpty(imgs)) {
            return Collections.emptyList();
        }
        List<ImageAuditInfo> auditInfos = new ArrayList<>(imgs.size());
        for (String itemUrl : imgs) {
            ImageAuditInfo auditInfo = new ImageAuditInfo();
            auditInfo.setPicId(System.currentTimeMillis());
            auditInfo.setPicUrl(itemUrl);
            auditInfos.add(auditInfo);
        }
        return auditInfos;
    }

    private String buildWaimaiRiskParam(long senderId) {
        WaimaiRiskParams params = new WaimaiRiskParams();
        params.setAuditMode(AUDIT_MODE);
        params.setIsIm(false);
        params.setAmbiguousPass(true);
        params.setAppkey(APP_KEY);
        params.setTypeDesc("address save");
        params.setOversea(true);
        params.setServiceLine(SERVICE_LINE);
        params.setSender_role(SENDER_ROLE);
        params.setSender_id(senderId);
        return Jsons.writeToString(params);
    }
}
