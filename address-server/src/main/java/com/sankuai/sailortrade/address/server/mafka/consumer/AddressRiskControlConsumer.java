package com.sankuai.sailortrade.address.server.mafka.consumer;

import com.meituan.mafka.client.consumer.ConsumeStatus;
import com.meituan.mafka.client.consumer.IMessageListener;
import com.meituan.mafka.client.message.MafkaMessage;
import com.meituan.mafka.client.message.MessagetContext;
import com.sankuai.meituan.canyin.risk.virbius.thrift.vo.content.review.common.ServerStatusCodeEnum;
import com.sankuai.meituan.canyin.risk.virbius.thrift.vo.content.review.image.ImageAuditResult;
import com.sankuai.meituan.canyin.risk.virbius.thrift.vo.content.review.image.RiskContentReviewImageResult;
import com.sankuai.sailortrade.address.client.user.enums.ImgStatusEnum;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.dao.domain.UserAddressSnapshot;
import com.sankuai.sailortrade.address.server.bo.ImgBizData;
import com.sankuai.sailortrade.address.server.constant.CommonConstant;
import com.sankuai.sailortrade.address.server.dao.UserAddressDao;
import com.sankuai.sailortrade.address.server.dao.UserAddressSnapshotDao;
import com.sankuai.sailortrade.address.server.enums.ImgItem;
import com.sankuai.sailortrade.address.server.mcc.GraySwitchConfig;
import com.sankuai.sailortrade.address.server.service.UserAddressSnapshotService;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.Jsons;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.sankuai.sailortrade.address.server.constant.RiskImageConstant.ADDRESS_IMAGE_TYPE;

/**
 * 异步送审结果消息
 * https://km.sankuai.com/collabpage/594737829
 */
@Service
@Slf4j
public class AddressRiskControlConsumer implements IMessageListener {

    @Resource
    private UserAddressDao userAddressDao;
    @Resource
    private UserAddressSnapshotService userAddressSnapshotService;

    @Override
    public ConsumeStatus recvMessage(MafkaMessage message, MessagetContext messagetContext) {
        String body = (String) message.getBody();
        try {
            log.info("#RiskControlConsumer.recvMessage#start,body={}", body);
            RiskContentReviewImageResult resultBo = Jsons.parse(body, RiskContentReviewImageResult.class);
            if(!Objects.equals(resultBo.getType(), ADDRESS_IMAGE_TYPE)) {
                log.info("#RiskControlConsumer.recvMessage# not address risk control msg, skip");
                return ConsumeStatus.CONSUME_SUCCESS;
            }
            if (ServerStatusCodeEnum.OK.getValue() != resultBo.getCode()) {
                log.error("##RiskControlConsumer.recvMessage.revMessage# result error, resultBo:{}", resultBo);
                return ConsumeStatus.CONSUME_SUCCESS;
            }
            String bizData = resultBo.getBizData();
            ImgBizData imgBizData = Jsons.parse(bizData, ImgBizData.class);
            List<String> passImgs = imgBizData.getImgs();
            List<String> notPassImgs = new ArrayList<>();
            // riskResultCode不为0表示有图片没通过审核
            if (resultBo.getRiskResultCode() != 0) {
                // auditResult是返回的没过审的图片  详细文档参考: https://km.sankuai.com/page/237744136#id-3.2.%E5%87%BA%E5%8F%82
                List<ImageAuditResult> auditResult = resultBo.getAuditResult();
                notPassImgs = auditResult.stream().map(ImageAuditResult::getPicUrl).collect(Collectors.toList());
                passImgs.removeAll(notPassImgs);
            }

            long addressId = imgBizData.getAddressId();
            UserAddress userAddress = userAddressDao.getById(addressId);

            if(GraySwitchConfig.UPDATE_EXTRA_IMG_ANTIFRAUD.canShowNewBizEntryByThousand(userAddress.getUserId())) {
                log.info("call updateAddressAndSnapshotV2, userId={}, addressId={}", userAddress.getUserId(), addressId);
                updateAddressAndSnapshotV2(imgBizData, passImgs, notPassImgs);
            } else {
                log.info("call updateAddressAndSnapshotV1, userId={}, addressId={}", userAddress.getUserId(), addressId);
                updateAddressAndSnapshotV1(imgBizData, passImgs, notPassImgs);
            }

        } catch (Exception e) {
            log.error("#RiskControlConsumer.recvMessage#error,body={}", body, e);
            return ConsumeStatus.RECONSUME_LATER;
        }
        return ConsumeStatus.CONSUME_SUCCESS;
    }

    public void updateAddressAndSnapshotV1(ImgBizData imgBizData, List<String> passImgs, List<String> notPassImgs) {
        String snapshotCode = updateAddressImgs(imgBizData, passImgs, notPassImgs);
        userAddressSnapshotService.updateSnapshotAddressImgs(snapshotCode, passImgs, notPassImgs);
    }

    public void updateAddressAndSnapshotV2(ImgBizData imgBizData, List<String> passImgs, List<String> notPassImgs) {
        UserAddress userAddress = updateAddressImgsV2(imgBizData, passImgs, notPassImgs);
        if (Objects.isNull(userAddress)) {
            log.info("#UserAddressSnapshotServiceImpl.updateSnapshotAddressImgsV2# current address is null, skip");
            return;
        }
        userAddressSnapshotService.updateSnapshotAddressImgsV2(userAddress);
    }

    /**
     * 更新地址图片审核信息
     */
    private String updateAddressImgs(ImgBizData imgBizData, List<String> passImgs, List<String> notPassImgs) {
        if(CollectionUtils.isEmpty(passImgs) && CollectionUtils.isEmpty(notPassImgs)) {
            return null;
        }
        long addressId = imgBizData.getAddressId();
        UserAddress userAddress = userAddressDao.getById(addressId);
        Map<String, Object> map = Jsons.readFromString(userAddress.getExtra());
        List<Map<String, Object>> currentImgInDB = (List<Map<String, Object>>) map.get(CommonConstant.IMGS);
        if(!map.containsKey(CommonConstant.IMGS) || CollectionUtils.isEmpty(currentImgInDB)) {
            log.info("#AddressRiskControlConsumer.recvMessage# current address (addressId={}) has no imgs in db, skip", addressId);
            return null;
        }
        List<ImgItem> updateImgs = new ArrayList<>();
        for (Map<String, Object> item : currentImgInDB) {
            ImgItem updateItem = new ImgItem();
            String url = (String) item.get(CommonConstant.IMG_URL);
            int status = (int) Optional.ofNullable(item.get(CommonConstant.IMG_STATUS)).orElse(ImgStatusEnum.WAITING_AUDIT.getCode());
            if (passImgs.contains(url)) {
                status = ImgStatusEnum.AUDIT_PASS.getCode();
            } else if (notPassImgs.contains(url)) {
                status =ImgStatusEnum.AUDIT_REJECT.getCode();
            }
            updateItem.setUrl(url);
            updateItem.setStatus(status);
            updateImgs.add(updateItem);
        }
        map.put(CommonConstant.IMGS, updateImgs);
        String updateExtra = Jsons.writeToString(map);
        userAddressDao.updateExtraById(addressId, updateExtra);

        CatUtils.monitorLogBatchEvent(CatUtils.ADDRESS_SAVE,"img_risk", imgBizData.getImgs().size(), notPassImgs.size(), imgBizData.getRegion());

        return userAddress.getAddressSnapshotCode();
    }

    private UserAddress updateAddressImgsV2(ImgBizData imgBizData, List<String> passImgs, List<String> notPassImgs) {
        if(CollectionUtils.isEmpty(passImgs) && CollectionUtils.isEmpty(notPassImgs)) {
            return null;
        }
        long addressId = imgBizData.getAddressId();
        UserAddress userAddress = userAddressDao.getById(addressId);
        Map<String, Object> map = Jsons.readFromString(userAddress.getExtra());
        List<Map<String, Object>> currentImgInDB = (List<Map<String, Object>>) map.get(CommonConstant.IMGS);
        if(!map.containsKey(CommonConstant.IMGS) || CollectionUtils.isEmpty(currentImgInDB)) {
            log.info("#AddressRiskControlConsumer.recvMessage# current address (addressId={}) has no imgs in db, skip", addressId);
            return null;
        }
        List<ImgItem> updateImgs = new ArrayList<>();
        for (Map<String, Object> item : currentImgInDB) {
            ImgItem updateItem = new ImgItem();
            String url = (String) item.get(CommonConstant.IMG_URL);
            int status = (int) Optional.ofNullable(item.get(CommonConstant.IMG_STATUS)).orElse(ImgStatusEnum.WAITING_AUDIT.getCode());
            if (passImgs.contains(url)) {
                status = ImgStatusEnum.AUDIT_PASS.getCode();
            } else if (notPassImgs.contains(url)) {
                status =ImgStatusEnum.AUDIT_REJECT.getCode();
            }
            updateItem.setUrl(url);
            updateItem.setStatus(status);
            updateImgs.add(updateItem);
        }
        map.put(CommonConstant.IMGS, updateImgs);
        String updateExtra = Jsons.writeToString(map);
        userAddressDao.updateExtraById(addressId, updateExtra);
        userAddress.setExtra(updateExtra);

        CatUtils.monitorLogBatchEvent(CatUtils.ADDRESS_SAVE,"img_risk", imgBizData.getImgs().size(), notPassImgs.size(), imgBizData.getRegion());

        return userAddress;
    }
}
