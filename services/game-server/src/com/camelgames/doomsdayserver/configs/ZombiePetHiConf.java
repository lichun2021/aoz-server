package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ZombiePetHiConf extends MessageBase {
    int gid;
    String text;
    String name;
	String act;
    String soundEffect;
    int petGid;

    public void init(Row row) {
        gid = row.getInt("gid");
        text = row.getString("text");
        name = row.getString("name");
        act = row.getString("action");
        soundEffect = row.getString("soundEffect");
        petGid = row.getInt("petGid");
    }
    
    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
    
    @MessageField(name = "text")
    public String getText() {
		return text;
	}

    @MessageField(name = "name")
	public String getName() {
		return name;
	}

    @MessageField(name = "act")
	public String getAct() {
		return act;
	}

    @MessageField(name = "s_e")
	public String getSoundEffect() {
		return soundEffect;
	}

    @MessageField(name = "p_gid")
	public int getPetGid() {
		return petGid;
	}
    

}
