package com.sankuai.sailortrade.address.server.mcc;

import com.meituan.xframe.config.annotation.ConfigValue;
import com.sankuai.sailortrade.address.server.dto.PhoneReplaceZeroCond;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Getter
public class ConfigClient {

    @ConfigValue(defaultValue = "true")
    public boolean i18nDegrade;

    @ConfigValue(defaultValue = "true")
    public boolean i18nLbsCityDegrade;

    @ConfigValue(defaultValue = "false")
    public boolean addressStructDegrade;

    @ConfigValue(defaultValue = "1.8.500")
    public String expPopUpAppVersion;

    @ConfigValue(defaultValue = "sailor_address_exp_pop_up")
    public String expPopUpSceneKey;

    @ConfigValue(defaultValue = "sailor_address_exp_pop_up_exp1")
    public String expPopUpNewStyleGroupId;

    @ConfigValue(defaultValue = "sailor_address_exp_pop_up_exp2")
    public String expPopUpOldStyleGroupId;

    @ConfigValue(defaultValue = "false")
    public boolean checkPhoneDegrade;

    @ConfigValue(defaultValue = "false")
    public boolean degradeForMeituanPoi;

    @ConfigValue(defaultValue = "false")
    public boolean degradeForImgLabel;

    /**
     * 地址标签-icon配置
     */
    @ConfigValue(defaultValue = "{}")
    public Map<Integer, String> labelType2Icon;

    @ConfigValue(defaultValue = "{}")
    public Map<Integer, String> labelType2IconKeeta3_0;

    @ConfigValue(defaultValue = "[]")
    public List<String> blackImgUrls;

    // 区号对应的手机号首位0删除条件配置
    @ConfigValue(key = "iter2PhoneZeroReplaceMap", defaultValue = "{\"966\":{\"len\":10,\"ignoreLen\":false}}")
    public Map<String, PhoneReplaceZeroCond> iter2PhoneZeroReplaceMap;

    @ConfigValue(key = "selectByPointGrayThreshold", defaultValue = "0")
    public int selectByPointGrayThreshold;

    @ConfigValue(key = "selectPointDiffSwitch", defaultValue = "true")
    public boolean selectPointDiffSwitch;

    @ConfigValue(key = "popUpAddressNumLimit", defaultValue = "10")
    public int popUpAddressNumLimit;

    public String expParamKey = "style";

    @ConfigValue(key = "expPopUpV2SceneKey", defaultValue = "homepage_address_exp_scenekey")
    public String expPopUpV2SceneKey;
    @ConfigValue(key = "expPopUpV2GroupKey", defaultValue = "homepage_address_exp2_exp1")
    public String expPopUpV2GroupKey;
    @ConfigValue(key = "expPopUpV2Switch", defaultValue = "true")
    public boolean expPopUpV2Switch;

    @ConfigValue(key = "popUpSortDegradeSwitch", defaultValue = "false")
    public boolean popUpSortDegradeSwitch;

    @ConfigValue(key = "expPopUpV2AppVersion", defaultValue = "2.1.400")
    public String expPopUpV2AppVersion;

    @ConfigValue(key = "timeRangeSwitch", defaultValue = "true")
    public boolean timeRangeSwitch;

    @ConfigValue(key = "popV2ExpExcludeRegion", defaultValue = "[\"SA\"]")
    public List<String> popV2ExpExcludeRegion;


    @ConfigValue(key = "batchSnapshotQuerySize", defaultValue = "50")
    public int batchSnapshotQuerySize;

    @ConfigValue(key = "snapshotCacheTimeout", defaultValue = "100")
    public long snapshotCacheTimeout;

    // 5天
    @ConfigValue(key = "snapshotSquirrelExpireTime", defaultValue = "432000")
    public int snapshotSquirrelExpireTime;

    // 7天
    @ConfigValue(key = "snapshotCellarExpireTime", defaultValue = "604800")
    public int snapshotCellarExpireTime;

    @ConfigValue(key = "encryptTaskSwitch", defaultValue = "false")
    public boolean encryptTaskSwitch;

    @ConfigValue(key = "snapshotCellarArea", defaultValue = "417")
    public short snapshotCellarArea;

    @ConfigValue(key = "flushDiffSkip", defaultValue = "false")
    public boolean flushDiffSkip;

    @ConfigValue(key = "querySqSwitch", defaultValue = "true")
    public boolean querySqSwitch;

    @ConfigValue(key = "queryCellarSwitch", defaultValue = "true")
    public boolean queryCellarSwitch;


    @ConfigValue(key = "openUpdateMethod", defaultValue = "false")
    public boolean openUpdateMethod;

    @ConfigValue(key = "badUserNameParam", defaultValue = "{\n" +
            "  \"items\" : [{\n" +
            "    \"id\" : \"3609200\",\n" +
            "    \"userId\" : \"10000003276971\",\n" +
            "    \"beforeName\" : \"coB809172293\",\n" +
            "    \"afterName\" : \"v1H615033357\"\n" +
            "  } ]\n" +
            "}")
    public String badUserNameParam;

    @ConfigValue(key = "firstPageAddressDistance", defaultValue = "300")
    public Integer firstPageAddressDistance;

    @ConfigValue(key = "presentAllAddress", defaultValue = "false")
    public boolean presentAllAddress;

    @ConfigValue(key = "regionsOfHKSA", defaultValue = "[\"HK\",\"SA\"]")
    public List<String> regionsOfHKSA;

    @ConfigValue(key = "regionsOfGccMega", defaultValue = "[\"QA\",\"AE\",\"KW\",\"BR\"]")
    public List<String> regionsOfGccMega;

    @ConfigValue(key = "needPoiCheckRegionInEU", defaultValue = "[\"QA\",\"AE\",\"KW\",\"BR\"]")
    public List<String> needPoiCheckRegionInEU;

    @ConfigValue(key = "poiCheckRelatedParamsGCC", defaultValue = "[\"street\", \"streetName\", \"streetNumber\", \"buildingName\", \"block\"]")
    public List<String> poiCheckRelatedParamsGCC;

    @ConfigValue(key = "structTypeList", defaultValue = "[\"0\", \"1\",\"2\", \"3\", \"4\", \"100\"]")
    public List<String> structTypeList;

    // detailsV2全字段拼接模板，用于一次性送审保时捷
    @ConfigValue(key = "allPossibleDetailsV2Template", defaultValue = "{additionalDirection},{block},{unitOrFloor},{aptNumber/Company},{avenue/way},{buildingName},{street},{streetName},{streetNumber}")
    public String allPossibleDetailsV2Template = "{additionalDirection},{block},{unitOrFloor},{aptNumber/Company},{avenue/way},{buildingName},{street},{streetName},{streetNumber}";

    // addressStruct中用于拼接结构化地址长文本的字段
    @ConfigValue(key = "addressStructFieldsForBrief", defaultValue = "[\"premise\", \"subPremise\", \"mainText\", \"district\", \"city\", \"province\", \"country\"]")
    public List<String> addressStructFieldsForBrief;
}
