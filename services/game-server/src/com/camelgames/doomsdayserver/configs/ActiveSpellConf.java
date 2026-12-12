package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ActiveSpellConf extends MessageBase {
    int gid;
    int sideType;
    int skillType;
    float animTime;
    float dmgTime;
    int castLimit;
    int castWait;
    int castType;
    int castData;
    List<Integer> effects;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        sideType = row.getCellByName("sideType").getInt();
        skillType = row.getCellByName("skillType").getInt();
        animTime = row.getCellByName("animTime").getFloat();
        dmgTime = row.getCellByName("dmgTime").getFloat();
        castLimit = row.getCellByName("castLimit").getInt();
        castWait = row.getCellByName("castWait").getInt();
        castType = row.getCellByName("castType").getInt();
        castData = row.getCellByName("castData").getInt();
        String effectStr = row.getCellByName("effectData").getString("");
        if (!StringUtils.isEmpty(effectStr)) {
            effects = GameUtility.splitAsIntegerList(effectStr.replace(';', ','), ",");
        } else {
            effects = new ArrayList<Integer>();
        }
        Assertion.isTrue(effects.size() % 3 == 0, "active spell config effectData error!gid=%d, effectData=%s", gid, effectStr);
    }

    @MessageField(name = "effs")
    public List<Integer> getEffects() {
        return effects;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "side_t")
    public int getSideType() {
        return sideType;
    }

    @MessageField(name = "skill_t")
    public int getSkillType() {
        return skillType;
    }

    @MessageField(name = "a_t")
    public float getAnimTime() {
        return animTime;
    }

    @MessageField(name = "d_t")
    public float getDmgTime() {
        return dmgTime;
    }

    @MessageField(name = "c_l")
    public int getCastLimit() {
        return castLimit;
    }

    @MessageField(name = "c_w")
    public int getCastWait() {
        return castWait;
    }

    @MessageField(name = "c_t")
    public int getCastType() {
        return castType;
    }

    @MessageField(name = "c_d")
    public int getCastData() {
        return castData;
    }
}
