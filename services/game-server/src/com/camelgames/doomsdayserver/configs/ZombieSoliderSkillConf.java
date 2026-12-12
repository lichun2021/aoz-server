package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ZombieSoliderSkillConf extends MessageBase {
    int gid;
    String name;
    String desc;
    String effectData;
   

    public void init(Row row) {
        gid = row.getInt("gid");
        name = row.getString("name");
        desc = row.getString("desc");
        effectData = row.getString("effectdata");
    }
    
    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
    
    @MessageField(name = "name")
    public String getName() {
        return name;
    }
    
    @MessageField(name = "desc")
    public String getDesc() {
        return desc;
    }
    
    @MessageField(name = "e_d")
    public String getEffectData() {
        return effectData;
    }
}
