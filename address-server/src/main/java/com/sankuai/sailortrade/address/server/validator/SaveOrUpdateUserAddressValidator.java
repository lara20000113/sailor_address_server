package com.sankuai.sailortrade.address.server.validator;

import com.sankuai.meituan.i18n.MPhone;
import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import com.sankuai.sailortrade.address.server.configuration.I18nClientHolder;
import com.sankuai.sailortrade.address.server.enums.I18nEnum;
import com.sankuai.sailortrade.address.server.enums.LionKeyEnum;
import com.sankuai.sailortrade.address.server.enums.PhoneRegularExp;
import com.sankuai.sailortrade.address.server.utils.CatConstant;
import com.sankuai.sailortrade.address.server.utils.CatUtils;
import com.sankuai.sailortrade.address.server.utils.StringUtilHelper;
import com.sankuai.sailortrade.common.component.helper.ApiContextHelper;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * @author : panzm
 * Created on 2023/1/1
 */
public class SaveOrUpdateUserAddressValidator {

    public static void validateArgument(SaveOrUpdateUserAddressRequest request, boolean checkPhoneDegrade) {
        //系统传参异常（如入参传空、地址经纬度取值不正确、用户ID为空、称呼取值不正确）
        checkArgument(Objects.nonNull(request), "");
        checkArgument(Objects.nonNull(request.getOperateType()), "");
        UserAddressDto userAddressDto = request.getUserAddress();
        checkArgument(Objects.nonNull(userAddressDto), "");
        // checkArgument(Objects.nonNull(userAddressDto.getGenderId())
        //         && StringUtils.isNotEmpty(GenderUtils.getGenderString(userAddressDto.getGenderId())), " 称呼取值不正确");

        //联系人、定位地址、手机号为必填
        if(userAddressDto.getName() != null) {
            checkArgument(StringUtils.isNotBlank(userAddressDto.getName()), I18nClientHolder.basicClient.getText(I18nEnum.NOT_COMPLETE_ERROR.getKey()));
            if (userAddressDto.getName().length() > 30) {
                userAddressDto.setName(userAddressDto.getName().substring(0, 30));
            }
        }

//        checkArgument(StringUtils.isNotBlank(userAddressDto.getAddressName()),
//                I18nClientHolder.basicClient.getText(I18nEnum.NOT_COMPLETE_ERROR.getKey()));
        if (StringUtils.isNotBlank(userAddressDto.getAddressName())) {
            if (userAddressDto.getAddressName().length() > 100) {
                userAddressDto.setAddressName(userAddressDto.getAddressName().substring(0, 100));
            }
        }

        if (StringUtils.isNotBlank(userAddressDto.getHouseNumber())) {
            String houseNumber = StringUtilHelper.clearEnterAndTab(userAddressDto.getHouseNumber());
            if (houseNumber.length() >30) {
                userAddressDto.setHouseNumber(houseNumber.substring(0, 30));
            }else {
                userAddressDto.setHouseNumber(houseNumber);
            }
        }

        // addressLocation最大长度截取
        String addressLocation = userAddressDto.getAddressLocation();
        int maxLength = LionKeyEnum.USER_ADDRESS_LOCATION_MAX_LENGTH.getIntegerValue();
        if (StringUtils.isNotEmpty(addressLocation) && addressLocation.length() > maxLength) {
            //打点
            CatUtils.logCount(CatConstant.TYPE_ADDRESS_LOCATION_OUT_LENGTH, ApiContextHelper.getCommonParam().getRegion());
            userAddressDto.setAddressLocation(addressLocation.substring(0, maxLength));
        }

        if (StringUtils.isNotBlank(userAddressDto.getUnitNumber())) {
            String unitNumber = StringUtilHelper.clearEnterAndTab(userAddressDto.getUnitNumber());
            if (unitNumber.length() >30) {
                userAddressDto.setUnitNumber(unitNumber.substring(0, 30));
            }
        }

        if (StringUtils.isNotBlank(userAddressDto.getBuildingNumber())) {
            String buildingNumber = StringUtilHelper.clearEnterAndTab(userAddressDto.getBuildingNumber());
            if (buildingNumber.length() >30) {
                userAddressDto.setBuildingNumber(buildingNumber.substring(0, 30));
            }
        }

        if(userAddressDto.getLatitude() != null && userAddressDto.getLongitude() != null) {
            checkArgument(StringUtils.isNotBlank(userAddressDto.getLatitude())
                            && StringUtils.isNotBlank(userAddressDto.getLongitude()),
                    I18nClientHolder.basicClient.getText(I18nEnum.NOT_COMPLETE_ERROR.getKey()));

        }


        if(userAddressDto.getAddressLocation() != null) {
            checkArgument(org.springframework.util.StringUtils.hasText(userAddressDto.getAddressLocation()),
                    I18nClientHolder.basicClient.getText(I18nEnum.NOT_COMPLETE_ERROR.getKey()));
        }

        if(userAddressDto.getInterCode() != null) {
            checkArgument(StringUtils.isNotBlank(userAddressDto.getInterCode()) && StringUtils.isNumeric(userAddressDto.getInterCode()),
                    I18nClientHolder.basicClient.getText(I18nEnum.NOT_COMPLETE_ERROR.getKey()));
        }

        if(userAddressDto.getPhone() != null) {
            checkArgument(StringUtils.isNotBlank(userAddressDto.getPhone()) && userAddressDto.getPhone().length() <= 20 && StringUtils.isNumeric(userAddressDto.getPhone()),
                    I18nClientHolder.basicClient.getText(I18nEnum.NOT_COMPLETE_ERROR.getKey()));
        }

        if(userAddressDto.getInterCode() != null && userAddressDto.getPhone() != null) {
            //未通过手机号码格式校验
            if (checkPhoneDegrade) {
                boolean checkResult = PhoneRegularExp.isMobileNumber(userAddressDto.getInterCode(), userAddressDto.getPhone());
                CatUtils.monitorCheckPhone("check_phone", checkResult, ApiContextHelper.getCommonParam().getRegion());
                checkArgument(checkResult, I18nClientHolder.basicClient.getText(I18nEnum.PHONE_NUMBER_ERROR.getKey()));
            } else {
                boolean checkResult = MPhone.isValidPhoneByCountryCallingCodeSimple(userAddressDto.getPhone(), Integer.parseInt(userAddressDto.getInterCode()));
                CatUtils.monitorCheckPhone("check_phone_i18n", checkResult, ApiContextHelper.getCommonParam().getRegion());
                checkArgument(checkResult, I18nClientHolder.basicClient.getText(I18nEnum.PHONE_NUMBER_ERROR.getKey()));
            }
        }
    }
}
