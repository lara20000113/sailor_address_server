package com.sankuai.sailortrade.address.server.converter;

import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;


/**
 * @author : panzm
 * Created on 2023/1/1
 */
@Mapper(componentModel = "spring")
public interface UserAddressConverter {
    UserAddressConverter INSTANCE = Mappers.getMapper(UserAddressConverter.class);
    @Mappings({
            @Mapping(target = "userId", expression = "java(com.sankuai.sailortrade.common.component.helper.ApiContextHelper.getCommonParam().getUserId())"),
    })
    UserAddressBo dto2Bo(UserAddressDto request);

    @Mappings({
            @Mapping(target = "latestTime", expression = "java(request.getLatestTime())"),
            @Mapping(target = "extra", expression = "java(ConverterHelper.castExtra(request))"),
    })
    UserAddressDto bo2Dto(UserAddressBo request);

    @Mappings({
            @Mapping(source = "id", target = "addressId"),
            @Mapping(target = "addressAdminList", expression = "java(com.sankuai.sailortrade.address.server.utils.Jsons.parseArray(request.getAdminList(), AddressAdmin.class))"),
            @Mapping(target = "region", expression = "java(com.sankuai.sailortrade.address.server.utils.CommonParamUtil.getRegion(request.getInternational()))"),
    })
    UserAddressBo po2Bo(UserAddress request);

    @Mappings({
            @Mapping(source = "addressId", target = "id"),
            @Mapping(target = "adminList", expression = "java(com.sankuai.sailortrade.address.server.utils.Jsons.writeToString(request.getAddressAdminList()))"),
            @Mapping(target = "international", expression = "java(com.sankuai.sailortrade.address.server.utils.CommonParamUtil.getInternationalStr())"),
    })
    UserAddress bo2Po(UserAddressBo request);

}
