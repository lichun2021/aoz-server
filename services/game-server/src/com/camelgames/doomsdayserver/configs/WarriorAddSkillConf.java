package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class WarriorAddSkillConf extends MessageBase {
    int gid;
    float dmgTime;
    int castLimit;
    int castWait;
    int type;
    int castData;
    int target;
    String effects;
	public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        dmgTime = row.getCellByName("dmgTime").getFloat();
        castLimit = row.getCellByName("castLimit").getInt();
        castWait = row.getCellByName("castWait").getInt();
        type = row.getCellByName("type").getInt();
        castData = row.getCellByName("castData").getInt();
        target = row.getCellByName("target").getInt();
        effects = row.getCellByName("effectdata").getString("");
    }


    @MessageField(name = "gid")
    public int getGid() {
        return gid;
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

    @MessageField(name = "c_d")
    public int getCastData() {
        return castData;
    }
    
    @MessageField(name = "type")
    public int getType() {
		return type;
	}

    @MessageField(name = "tar")
	public int getTarget() {
		return target;
	}

    @MessageField(name = "effs")
	public String getEffects() {
		return effects;
	}

}
