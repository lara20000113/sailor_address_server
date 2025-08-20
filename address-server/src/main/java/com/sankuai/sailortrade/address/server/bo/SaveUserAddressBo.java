package com.sankuai.sailortrade.address.server.bo;

import com.sankuai.sailortrade.address.client.user.request.SaveOrUpdateUserAddressRequest;
import lombok.Data;

/**
 * @author : zzd
 * Created on 2023/8/9
 */
@Data
public class SaveUserAddressBo {
    private UserAddressBo userAddressBo;
    private SaveOrUpdateUserAddressRequest saveOrUpdateUserAddressRequest;

}
