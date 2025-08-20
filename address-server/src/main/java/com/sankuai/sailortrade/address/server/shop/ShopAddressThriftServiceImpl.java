package com.sankuai.sailortrade.address.server.shop;

import com.meituan.xframe.boot.thrift.autoconfigure.annotation.ThriftServerPublisher;
import com.sankuai.sailortrade.address.client.base.BaseResponse;
import com.sankuai.sailortrade.address.client.shop.request.BatchGetShopAddressRequest;
import com.sankuai.sailortrade.address.client.shop.request.GetShopAddressFromMasterRequest;
import com.sankuai.sailortrade.address.client.shop.request.GetShopAddressRequest;
import com.sankuai.sailortrade.address.client.shop.request.GetShopIdListByPointRequest;
import com.sankuai.sailortrade.address.client.shop.request.SaveOrUpdateShopAddressRequest;
import com.sankuai.sailortrade.address.client.shop.response.BatchGetShopAddressResponse;
import com.sankuai.sailortrade.address.client.shop.response.GetShopAddressResponse;
import com.sankuai.sailortrade.address.client.shop.response.GetShopIdListByPointResponse;
import com.sankuai.sailortrade.address.client.shop.service.ShopAddressThriftService;
import com.sankuai.sailortrade.address.server.bo.ShopAddressBo;
import com.sankuai.sailortrade.address.server.converter.ShopAddressConverter;
import com.sankuai.sailortrade.address.server.enums.QueryMasterScene;
import com.sankuai.sailortrade.address.server.filter.ProviderFilter;
import com.sankuai.sailortrade.address.server.mcc.ConfigClient;
import com.sankuai.sailortrade.address.server.shop.service.ShopAddressService;
import com.sankuai.sailortrade.address.server.utils.GrayUtilHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.thrift.TException;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * @author : panzm
 * Created on 2023/1/3
 */
@Slf4j
@ThriftServerPublisher(port = 8412, enableExtendProperty = true, filters = {ProviderFilter.class})
public class ShopAddressThriftServiceImpl implements ShopAddressThriftService {

    @Resource
    private ShopAddressService shopAddressService;

    @Override
    public BaseResponse<GetShopAddressResponse> getShopAddress(GetShopAddressRequest request) throws TException {
        BaseResponse<GetShopAddressResponse> response = new BaseResponse<>();
        ShopAddressBo shopAddressBo = shopAddressService.getShopAddress(request.getShopId(), false);
        GetShopAddressResponse data = new GetShopAddressResponse();
        data.setShopAddress(shopAddressBo == null ? null : ShopAddressConverter.INSTANCE.bo2dto(shopAddressBo, request.getLocale()));
        response.success(data);
        return response;
    }

    @Override
    public BaseResponse<GetShopAddressResponse> getShopAddressFromMaster(GetShopAddressFromMasterRequest request) throws TException {
        BaseResponse<GetShopAddressResponse> response = new BaseResponse<>();
        checkArgument(Objects.nonNull(request) && Objects.nonNull(request.getShopId()) && Objects.nonNull(request.getMasterScene()));
        checkArgument(QueryMasterScene.checkScene(request.getMasterScene()));

        ShopAddressBo shopAddressBo = shopAddressService.getShopAddress(request.getShopId(), true);
        GetShopAddressResponse data = new GetShopAddressResponse();
        data.setShopAddress(shopAddressBo == null ? null : ShopAddressConverter.INSTANCE.bo2dto(shopAddressBo, request.getLocale()));
        response.success(data);
        return response;
    }

    @Override
    public BaseResponse<BatchGetShopAddressResponse> batchGetShopAddress(BatchGetShopAddressRequest request) throws TException {
        BaseResponse<BatchGetShopAddressResponse> response = new BaseResponse<>();
        List<ShopAddressBo> shopAddressBos = shopAddressService.batchGetShopAddress(request.getShopIds());
        BatchGetShopAddressResponse data = new BatchGetShopAddressResponse();
        data.setShopAddressList(shopAddressBos.stream().map(x -> ShopAddressConverter.INSTANCE.bo2dto(x, request.getLocale())).collect(Collectors.toList()));
        response.success(data);
        return response;
    }

    @Override
    public BaseResponse<String> saveOrUpdateShopAddress(SaveOrUpdateShopAddressRequest request) throws TException {
        BaseResponse<String> response = new BaseResponse<>();
        boolean success = shopAddressService.saveOrUpdateShopAddress(ShopAddressConverter.INSTANCE.dto2Bo(request.getShopAddress()));
        response.success("");
        return response;
    }

    @Override
    public BaseResponse<GetShopIdListByPointResponse> getShopAddressByPoint(GetShopIdListByPointRequest request) throws TException {
        BaseResponse<GetShopIdListByPointResponse> response = new BaseResponse<>();
        List<Long> shopIdList= shopAddressService.getShopAddressByPoint(request.getPolygon(), request.getCityId());
        GetShopIdListByPointResponse data = new GetShopIdListByPointResponse();
        data.setShopIdList(shopIdList);
        response.success(data);
        return response;
    }
}
