package com.sankuai.sailortrade.address.server.converter;

import com.sankuai.sailor.delivery.lbs.thrift.vo.SailorCLbsAddressSearchPois;
import com.sankuai.sailortrade.address.client.user.dto.CheckDistancePoiDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;


/**
 * @author : zzd
 * Created on 2023/08/02
 */
@Mapper(componentModel = "spring")
public interface UserAddressCheckDistanceConverter {
    UserAddressCheckDistanceConverter INSTANCE = Mappers.getMapper(UserAddressCheckDistanceConverter.class);

    CheckDistancePoiDto boToDto(SailorCLbsAddressSearchPois request);

}
