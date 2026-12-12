package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ZombiePetGiftConf extends MessageBase {
	int gid;
    int type;
    String intimacyAction;
	String intimacySound;

    public void init(Row row) {
        gid = row.getInt("GID");
        type = row.getInt("type");
        intimacyAction = row.getString("intimacyAction");
        intimacySound = row.getString("intimacySound");
    }
    
    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
    
    @MessageField(name = "type")
    public int getType() {
		return type;
	}

    @MessageField(name = "inti_ac")
	public String getIntimacyAction() {
		return intimacyAction;
	}

    @MessageField(name = "inti_sou")
	public String getIntimacySound() {
		return intimacySound;
	}
   

}
