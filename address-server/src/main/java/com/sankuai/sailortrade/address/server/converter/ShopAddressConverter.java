package com.sankuai.sailortrade.address.server.converter;

import com.sankuai.sailortrade.address.client.shop.dto.ShopAddressDto;
import com.sankuai.sailortrade.address.dao.domain.ShopAddress;
import com.sankuai.sailortrade.address.server.bo.ShopAddressBo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * @author : panzm
 * Created on 2023/1/13
 */
@Mapper(componentModel = "spring")
public interface ShopAddressConverter {
    ShopAddressConverter INSTANCE = Mappers.getMapper(ShopAddressConverter.class);

    @Mappings({
            @Mapping(target = "extra", expression = "java(com.sankuai.sailortrade.address.server.dto.ShopAddressExtraDTO.convert2Extra(request.getAddressNameI18n()))")
    })
    ShopAddressBo dto2Bo(ShopAddressDto request);

    @Mappings({
            @Mapping(target = "addressNameI18n", expression = "java(com.sankuai.sailortrade.address.server.dto.ShopAddressExtraDTO.convert2AddressNameI18n(request.getExtra()))"),
            @Mapping(target = "addressName", expression = "java(com.sankuai.sailortrade.address.server.dto.ShopAddressExtraDTO.convert2AddressName(request.getExtra(), request.getAddressName(), locale, request.getShopId()))")
    })
    ShopAddressDto bo2dto(ShopAddressBo request, String locale);

    @Mappings({
    })
    ShopAddressBo po2bo(ShopAddress request);

    @Mappings({
    })
    ShopAddress bo2po(ShopAddressBo request);
}
