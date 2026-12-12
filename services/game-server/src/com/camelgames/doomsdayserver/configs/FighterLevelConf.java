package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.Map;

public class FighterLevelConf extends MessageBase {
    int gid;
    WarriorType wtype;
    int level;
    int costExp;
    int skillLevelMax;
    Map<Integer, Integer> effects;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        wtype = IdEnum.get(WarriorType.class, row.getCellByName("type").getInt());
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        costExp = row.getCellByName("costExp").getInt();
        skillLevelMax = row.getCellByName("skillLevelMax").getInt();
        effects = GameUtility.convertStringToIntMap(row.getString("effect"));
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "wty")
    public WarriorType getWtype() {
        return wtype;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "exp")
    public int getCostExp() {
        return costExp;
    }

    @MessageField(name = "slm")
    public int getSkillLevelMax() {
        return skillLevelMax;
    }

    @MessageField(name = "ef")
    public Map<Integer, Integer> getEffects() {
        return effects;
    }
}
