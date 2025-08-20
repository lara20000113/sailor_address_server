package com.sankuai.sailortrade.address.server.dto;

import com.sankuai.sailortrade.address.client.user.dto.UserAddressDto;
import lombok.Data;

import java.util.List;

@Data
public class PopUpAddressDTO {
    private List<UserAddressDto> popUpAddressDtos;
    private Integer userAddressCnt;
}
