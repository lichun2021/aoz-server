package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityTDWeaponConf extends MessageBase {
    int type;
    int openEnergy;
    int workTime;
    int speed;
    int gid;
    List<Float> attackData;

    public InCityTDWeaponConf() {

    }

    public InCityTDWeaponConf(Row row) {
        this.type =  row.getCellByName("type").getInt();
        this.openEnergy = row.getInt("openEnergy");
        this.workTime = row.getInt("workTime");
        this.speed = row.getInt("speed");
        this.gid = row.getInt("gid");
        this.attackData = GameUtility.convertStringToList(row.getString("attackData"), Float.class);
    }


    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "atk")
    public List<Float> getAttackData() {
        return attackData;
    }

    @MessageField(name = "o_e")
    public int getOpenEnergy() {
        return openEnergy;
    }

    @MessageField(name = "spd")
    public int getSpeed() {
        return speed;
    }

    @MessageField(name = "w_t")
    public int getWorkTime() {
        return workTime;
    }

}
