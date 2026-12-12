package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TrailTitanConf extends MessageBase {
    int id;
    int typeId;
    int gid;
    int stage;
    int skillLevel;
    int equipPartLevel;
    int equipSkillLevel;
    int power;

    public void init(Row row) {
        id = row.getInt("id");
        typeId = row.getInt("typeId");
        gid = row.getInt("levelGid");
        stage = row.getInt("stage");
        skillLevel = row.getInt("skillLevel");
        equipPartLevel = row.getInt("equipmentLevel");
        equipSkillLevel = row.getInt("equipmentSkillLevel");
        power = row.getInt("power");
    }

    @MessageField(name = "i")
    public int getId() {
        return id;
    }

    @MessageField(name = "t")
    public int getTypeId() {
        return typeId;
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

    @MessageField(name = "e_l")
    public int getEquipPartLevel() {
        return equipPartLevel;
    }

    @MessageField(name = "es_l")
    public int getEquipSkillLevel() {
        return equipSkillLevel;
    }

    @MessageField(name = "p")
    public int getPower() {
        return power;
    }
}
