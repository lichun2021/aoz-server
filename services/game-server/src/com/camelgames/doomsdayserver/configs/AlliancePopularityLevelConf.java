package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AlliancePopularityLevelConf extends MessageBase {

    int level;
    int xp;
	String res;

    public void init(Row row) {
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt(0));
        xp = row.getCellByName("xp").getInt();
        res = row.getCellByName("res").getString();
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }
    
    @MessageField(name = "res")
    public String getRes() {
		return res;
	}

    @MessageField(name = "xp")
	public int getXp() {
		return xp;
	}
}
