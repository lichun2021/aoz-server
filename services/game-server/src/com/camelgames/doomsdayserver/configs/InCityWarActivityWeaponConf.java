package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityWarActivityWeaponConf extends MessageBase {
    int type;
    int openEnergy;
    int workTime;
    int speed;
    int gid;
    List<Float> attackData;

    public InCityWarActivityWeaponConf() {

    }

    public InCityWarActivityWeaponConf(Row row) {
        this.type =  row.getCellByName("type").getInt();
        this.openEnergy = row.getInt("openEnergy");
        this.workTime = row.getInt("workTime");
        this.speed = row.getInt("speed");
        this.gid = row.getInt("gid");
        this.attackData = Collections.unmodifiableList(GameUtility.convertStringToList(row.getString("attackData"), Float.class));
    }

    @MessageField(name = "t", comments = "类型")
    public int getType() {
        return type;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "atk", comments = "伤害参数，浮点数组")
    public List<Float> getAttackData() {
        return attackData;
    }

    @MessageField(name = "o_e", comments = "开启需要能量")
    public int getOpenEnergy() {
        return openEnergy;
    }

    @MessageField(name = "spd", comments = "速度")
    public int getSpeed() {
        return speed;
    }

    @MessageField(name = "w_t", comments = "持续时间")
    public int getWorkTime() {
        return workTime;
    }
}
