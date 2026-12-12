package com.camelgames.doomsdayserver.bean.activity.incitywar;

import com.camelgames.Assertion;
import com.camelgames.tools.JsonUtils;
import com.google.common.hash.Hashing;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ClientBattleData {
    
    private final String myCheckSum;
    private final String key;
    private final Float score;
    private final Integer killCount;
    private final Object killRecord;
    private final Integer coreLevel;
    private final Integer weaponLevel;
    private final Object coreDetail;
    private final String dataCheckSum;
    private final Float costTime;
    private final Integer hp;
    
    public ClientBattleData(long userId, String summary) {
        this.myCheckSum = Hashing.sha256().hashString(summary, StandardCharsets.UTF_8).toString();
        Map data = JsonUtils.fromStringToMap(summary);
        Assertion.notNull(data, "user %d summary invalid! summary=%s", userId, summary);
        this.key = data.get("key").toString();
        this.score = Float.parseFloat(data.get("point").toString());
        this.killCount = Integer.parseInt(data.get("killCount").toString());
        this.killRecord = data.get("killRecord");
        this.coreLevel = Integer.parseInt(data.get("coreLevel").toString());
        this.weaponLevel = Integer.parseInt(data.get("level").toString());
        this.coreDetail = data.get("coreDetail");
        this.dataCheckSum = data.get("datachecksum").toString();
        this.costTime = data.containsKey("time") ? Float.parseFloat(data.get("time").toString()) : 0.0f;
        this.hp = Integer.parseInt(data.get("hp").toString());
    }

    public String getMyCheckSum() {
        return myCheckSum;
    }

    public String getKey() {
        return key;
    }

    public Float getScore() {
        return score;
    }

    public Integer getKillCount() {
        return killCount;
    }

    public Object getKillRecord() {
        return killRecord;
    }

    public Integer getCoreLevel() {
        return coreLevel;
    }

    public Integer getWeaponLevel() {
        return weaponLevel;
    }

    public Object getCoreDetail() {
        return coreDetail;
    }

    public String getDataCheckSum() {
        return dataCheckSum;
    }

    public Float getCostTime() {
        return costTime;
    }

    public Integer getHp() {
        return hp;
    }
}
