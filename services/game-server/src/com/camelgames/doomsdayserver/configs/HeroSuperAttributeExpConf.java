package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HeroSuperAttributeExpConf extends MessageBase {
    private int level;
    private int exp;
    
    public void init(Row row) {
        level = ConfUtil.getDataLevel(row.getInt("level"));
        exp = row.getInt("exp");
    }
    
    @MessageField(name="lv", comments="超凡属性的等级")
    public int getLevel() {
        return level;
    }
    
    @MessageField(name="exp", comments="升级的经验")
    public int getExp() {
        return exp;
    }
}
