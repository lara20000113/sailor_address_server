package com.sankuai.sailortrade.address.server.util;

import com.sankuai.sailortrade.address.dao.domain.UserAddress;
import com.sankuai.sailortrade.address.server.bo.UserAddressBo;
import com.sankuai.sailortrade.address.client.user.dto.AddressAdmin;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class UserAddressTestDataGenerator {

    public static List<UserAddressBo> generateTestUserAddressBos() {
        List<UserAddressBo> userAddressBos = new ArrayList<>();

        // 第一个UserAddressBo对象
        UserAddressBo address1 = new UserAddressBo();
        address1.setUserId(10033000000143L);
        address1.setAddressId(4350L);
        address1.setInterCode("86");
        address1.setLatitude("28.399099");
        address1.setLongitude("36.553582");
        List<AddressAdmin> adminList1 = new ArrayList<>();
        AddressAdmin admin1 = new AddressAdmin();
        admin1.setName("1150000058");
        admin1.setLevel(1);
        adminList1.add(admin1);
        AddressAdmin admin2 = new AddressAdmin();
        admin2.setName("110100");
        admin2.setLevel(2);
        adminList1.add(admin2);
        AddressAdmin admin3 = new AddressAdmin();
        admin3.setName("110105");
        admin3.setLevel(3);
        adminList1.add(admin3);
        address1.setAddressAdminList(adminList1);
        address1.setRegion("SA");
        address1.setCtime(1715329689106L);
        address1.setUtime(1715408307542L);
        address1.setStructType((byte) 1);
        userAddressBos.add(address1);

        // 第二个UserAddressBo对象
        UserAddressBo address2 = new UserAddressBo();
        address2.setUserId(10033000000143L);
        address2.setAddressId(4351L);
        address2.setInterCode("852");
        address2.setLatitude("28.401801");
        address2.setLongitude("36.556648");
        List<AddressAdmin> adminList2 = new ArrayList<>(adminList1);  // 复用之前的AdminList
        address2.setAddressAdminList(adminList2);
        address2.setRegion("SA");
        address2.setCtime(1715331581668L);
        address2.setUtime(1715408306800L);
        address2.setStructType((byte) 1);
        userAddressBos.add(address2);

        // 第三个UserAddressBo对象
        UserAddressBo address3 = new UserAddressBo();
        address3.setUserId(10033000000143L);
        address3.setAddressId(4352L);
        address3.setInterCode("852");
        address3.setLatitude("28.401801");
        address3.setLongitude("36.556648");
        List<AddressAdmin> adminList3 = new ArrayList<>(adminList2);  // 复用之前的AdminList
        address3.setAddressAdminList(adminList3);
        address3.setRegion("SA");
        address3.setCtime(1715332111318L);
        address3.setUtime(1715408305800L);
        address3.setStructType((byte) 0);
        userAddressBos.add(address3);

        // 第四个UserAddressBo对象
        UserAddressBo address4 = new UserAddressBo();
        address4.setUserId(10033000000143L);
        address4.setAddressId(4353L);
        address4.setInterCode("852");
        address4.setLatitude("88.401801");
        address4.setLongitude("36.556648");
        List<AddressAdmin> adminList4 = new ArrayList<>(adminList2);  // 复用之前的AdminList
        address4.setAddressAdminList(adminList4);
        address4.setRegion("HK");
        address4.setCtime(1715351103600L);
        address4.setUtime(1715408343154L);
        address4.setStructType((byte) 0);
        userAddressBos.add(address4);

        // 第五个UserAddressBo对象
        UserAddressBo address5 = new UserAddressBo();
        address5.setUserId(10033000000143L);
        address5.setAddressId(4354L);
        address5.setInterCode("852");
        address5.setLatitude("88.401801");
        address5.setLongitude("36.556648");
        List<AddressAdmin> adminList5 = new ArrayList<>(adminList2);  // 复用之前的AdminList
        address5.setAddressAdminList(adminList5);
        address5.setRegion("SA");
        address5.setCtime(1715409305800L);
        address5.setUtime(1715408341393L);
        address5.setStructType((byte) 0);
        userAddressBos.add(address5);

        // 第六个UserAddressBo对象
        UserAddressBo address6 = new UserAddressBo();
        address6.setUserId(10033000000143L);
        address6.setAddressId(4355L);
        address6.setInterCode("852");
        address6.setLatitude("88.401801");
        address6.setLongitude("36.556648");
        List<AddressAdmin> adminList6 = new ArrayList<>();
        AddressAdmin admin7 = new AddressAdmin();
        admin7.setName("110000");
        admin7.setLevel(1);
        adminList6.add(admin7);
        AddressAdmin admin8 = new AddressAdmin();
        admin8.setName("110100");
        admin8.setLevel(2);
        adminList6.add(admin8);
        AddressAdmin admin9 = new AddressAdmin();
        admin9.setName("110105");
        admin9.setLevel(3);
        adminList6.add(admin9);
        address6.setAddressAdminList(adminList6);
        address6.setRegion("HK");
        address6.setCtime(1715361103600L);
        address6.setUtime(1715361103600L);
        address6.setStructType((byte) 0);
        userAddressBos.add(address6);

        return userAddressBos;
    }

    public static List<UserAddress> generateTestUserAddresses() {
        List<UserAddress> userAddresses = new ArrayList<>();

        // 第一个 UserAddress 对象
        UserAddress address1 = new UserAddress();
        address1.setId(4350L);
        address1.setUserId(10033000000143L);
        address1.setInterCode("86");
        address1.setLatitude("28.399099");
        address1.setLongitude("36.553582");
        address1.setAdminList("[{\"name\":\"1150000058\",\"level\":1},{\"name\":\"110100\",\"level\":2},{\"name\":\"110105\",\"level\":3}]");
        address1.setInternational("{\"region\":\"SA\"}");
        address1.setCtime(1715329689106L);
        address1.setUtime(1715408307542L);
        address1.setStructType((byte) 1);
        userAddresses.add(address1);

        // 第二个 UserAddress 对象
        UserAddress address2 = new UserAddress();
        address2.setId(4351L);
        address2.setUserId(10033000000143L);
        address2.setInterCode("852");
        address2.setLatitude("28.401801");
        address2.setLongitude("36.556648");
        address2.setAdminList("[{\"name\":\"1150000058\",\"level\":1},{\"name\":\"110100\",\"level\":2},{\"name\":\"110105\",\"level\":3}]");
        address2.setInternational("{\"region\":\"SA\"}");
        address2.setCtime(1715331581668L);
        address2.setUtime(1715408306800L);
        address2.setStructType((byte) 1);
        userAddresses.add(address2);

        // 第三个 UserAddress 对象
        UserAddress address3 = new UserAddress();
        address3.setId(4352L);
        address3.setUserId(10033000000143L);
        address3.setInterCode("852");
        address3.setLatitude("28.401801");
        address3.setLongitude("36.556648");
        address3.setAdminList("[{\"name\":\"1150000058\",\"level\":1},{\"name\":\"110100\",\"level\":2},{\"name\":\"110105\",\"level\":3}]");
        address3.setInternational("{\"region\":\"SA\"}");
        address3.setCtime(1715332111318L);
        address3.setUtime(1715408305800L);
        address3.setStructType((byte) 0);
        userAddresses.add(address3);

        // 第四个 UserAddress 对象
        UserAddress address4 = new UserAddress();
        address4.setId(4353L);
        address4.setUserId(10033000000143L);
        address4.setInterCode("852");
        address4.setLatitude("88.401801");
        address4.setLongitude("36.556648");
        address4.setAdminList("[{\"name\":\"1150000058\",\"level\":1},{\"name\":\"110100\",\"level\":2},{\"name\":\"110105\",\"level\":3}]");
        address4.setInternational("{\"region\":\"HK\"}");
        address4.setCtime(1715351103600L);
        address4.setUtime(1715408343154L);
        address4.setStructType((byte) 0);
        userAddresses.add(address4);

        // 第五个 UserAddress 对象
        UserAddress address5 = new UserAddress();
        address5.setId(4354L);
        address5.setUserId(10033000000143L);
        address5.setInterCode("852");
        address5.setLatitude("88.401801");
        address5.setLongitude("36.556648");
        address5.setAdminList("[{\"name\":\"1150000058\",\"level\":1},{\"name\":\"110100\",\"level\":2},{\"name\":\"110105\",\"level\":3}]");
        address5.setInternational("{\"region\":\"SA\"}");
        address5.setCtime(1715409305800L);
        address5.setUtime(1715408341393L);
        address5.setStructType((byte) 0);
        userAddresses.add(address5);

        // 第六个 UserAddress 对象
        UserAddress address6 = new UserAddress();
        address6.setId(4355L);
        address6.setUserId(10033000000143L);
        address6.setInterCode("852");
        address6.setLatitude("88.401801");
        address6.setLongitude("36.556648");
        address6.setAdminList("[{\"name\":\"110000\",\"level\":1},{\"name\":\"110100\",\"level\":2},{\"name\":\"110105\",\"level\":3}]");
        address6.setInternational("{\"region\":\"HK\"}");
        address6.setCtime(1715361103600L);
        address6.setUtime(1715361103600L);
        address6.setStructType((byte) 0);
        userAddresses.add(address6);

        return userAddresses;
    }

}