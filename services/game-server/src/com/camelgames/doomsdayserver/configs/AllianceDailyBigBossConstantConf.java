package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AllianceDailyBigBossConstantConf extends MessageBase {

    private int bossId;
    private List<Integer> bossBuff = Lists.newArrayList();
    private int bossPower;
    private long loopCD = 7 * Time.Day;

    public void init(Map<String, Row> rowMap) {
        bossId = rowMap.get("bossId").getCellByName("value").getInt();
        bossPower = rowMap.get("bossPower").getCellByName("value").getInt();
        bossBuff = GameUtility.convertStringToList(rowMap.get("bossBuff").getCellByName("value").getString().replace(";", ","), Integer.class);
        loopCD = rowMap.get("loopCD").getCellByName("value").getInt() * Time.Day;
        Assertion.isTrue(loopCD > 0, "alliance_dailybigboss_constant conf error");
    }

    public int getBossId() {
        return bossId;
    }

    public List<Integer> getBossBuff() {
        return bossBuff;
    }

    public int getBossPower() {
        return bossPower;
    }

    public long getLoopCD() {
        return loopCD;
    }

}
