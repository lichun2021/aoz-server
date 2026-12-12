package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HeroSkillLevelCostConf extends MessageBase {
    int level;
    int exp;
    int exp1;

    public void init(Row row) {
        level = ConfUtil.getDataLevel(row.getInt("level"));
        exp = row.getInt("exp");
        exp1 = row.getInt("exp1");
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "exp")
    public int getExp() {
        return exp;
    }

    @MessageField(name = "exp1")
    public int getExp1() {
        return exp1;
    }
}
