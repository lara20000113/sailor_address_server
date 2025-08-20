package com.sankuai.sailortrade.address.server;

import com.sankuai.meituan.i18n.MPhone;
import org.junit.Assert;
import org.junit.Test;

public class SaveOrUpdateUserAddressValidatorTest {

    @Test
    public void testCheckValidSAPhone() {
        String phone = "112345678";
        Integer iterCode = 966;
        boolean result = MPhone.isValidPhoneByCountryCallingCodeSimple(phone, iterCode);
        Assert.assertTrue(result);
    }

    @Test
    public void testCheckInValidSAPhone() {
        String phone = "1234567890123456789";
        Integer iterCode = 966;
        boolean result = MPhone.isValidPhoneByCountryCallingCodeSimple(phone, iterCode);
        Assert.assertFalse(result);
    }

    @Test
    public void testCheckValidHKPhone() {
//        String phone = "61566902";
        String phone = "595067291";
        Integer iterCode = 852;
        boolean result = MPhone.isValidPhoneByCountryCallingCodeSimple(phone, iterCode);
        Assert.assertTrue(result);
    }

    @Test
    public void testCheckInValidHKPhone() {
        String phone = "615669021111";
        Integer iterCode = 852;
        boolean result = MPhone.isValidPhoneByCountryCallingCodeSimple(phone, iterCode);
        Assert.assertFalse(result);
    }

    @Test
    public void testCheckSAValidVirtualPhone() {
        String phone = "9225738734";
        Integer interCode = 966;
        boolean result = MPhone.isValidPhoneByCountryCallingCodeSimple(phone, interCode);
        Assert.assertTrue(result);

    }

    @Test
    public void testCheckSAInvalidVirtualPhone() {
        String phone = "922573873499";
        Integer interCode = 966;
        boolean result = MPhone.isValidPhoneByCountryCallingCodeSimple(phone, interCode);
        Assert.assertFalse(result);

    }

    @Test
    public void testLibPhoneCheckInValidPhone() {
        String phone = "1234567890123456789";
        Integer iterCode = 966;
        boolean result = MPhone.isValidPhoneByCountryCallingCode(phone, iterCode);
        Assert.assertFalse(result);
    }

    @Test
    public void testLibPhoneCheckValidPhone() {
        String phone = "59506729";
        Integer iterCode = 852;
        boolean result = MPhone.isValidPhoneByCountryCallingCode(phone, iterCode);
        Assert.assertTrue(result);
    }
}
