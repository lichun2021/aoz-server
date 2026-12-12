package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TrailWarplaneConf extends MessageBase {
    int id;
    int gid;
    int stage;
    int skillLevel;
    int typeId;
    int power;

    public void init(Row row) {
        id = row.getInt("id");
        gid = row.getInt("levelGid");
        stage = row.getInt("stage");
        skillLevel = row.getInt("skillLevel");
        typeId = row.getInt("typeId");
        power = row.getInt("power");
    }

    @MessageField(name = "t")
    public int getTypeId() {
        return typeId;
    }

    @MessageField(name = "i")
    public int getId() {
        return id;
    }

    @MessageField(name = "lg")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "s")
    public int getStage() {
        return stage;
    }

    @MessageField(name = "s_l")
    public int getSkillLevel() {
        return skillLevel;
    }

    @MessageField(name = "p")
    public int getPower() {
        return power;
    }
}
