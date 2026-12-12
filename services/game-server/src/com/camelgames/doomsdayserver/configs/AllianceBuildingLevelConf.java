package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceBuildingLevelConf extends MessageBase {

    int gid;
    int level;
    int allianceScore;

    Map<Integer, Integer> effectMap;
    int effGid;
    int effValue;

    int minDonateLevel;
    String alliCityOpen;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        minDonateLevel = row.getCellByName("minDonateLevel").getInt();
        allianceScore = row.getCellByName("xp").getInt();
        effGid = row.getCellByName("effGid").getInt();
        effValue = row.getCellByName("effValue").getInt();
        alliCityOpen = row.getCellByName("alli_city_open").getString();

        effectMap = new HashMap<Integer, Integer>();
        effectMap.put(effGid, effValue);
        effectMap = Collections.unmodifiableMap(effectMap);
    }

    public int getGid() {
        return gid;
    }

    @MessageField(name = "lvl")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "as")
    public int getAllianceScore() {
        return allianceScore;
    }

    public Map<Integer, Integer> getEffectMap() {
        return effectMap;
    }

    @MessageField(name = "eg")
    public int getEffGid() {
        return effGid;
    }

    @MessageField(name = "ev")
    public int getEffValue() {
        return effValue;
    }


    @MessageField(name = "mdl")
    public int getMinDonateLevel() {
        return minDonateLevel;
    }
    
    @MessageField(name = "all_c_o")
    public String getAlliCityOpen(){
        return alliCityOpen;
    }

}
