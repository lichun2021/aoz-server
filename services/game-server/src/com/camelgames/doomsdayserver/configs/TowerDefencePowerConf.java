package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TowerDefencePowerConf extends MessageBase {
    int rate;
    int buildingPower;
    int techPower;
    int heroPower;
    int devicePower;

    public TowerDefencePowerConf() {

    }

    public TowerDefencePowerConf(Row row) {
        this.rate = row.getInt("rate");
        this.buildingPower = row.getInt("buildPower");
        this.techPower = row.getInt("technologyPower");
        this.heroPower = row.getInt("heroPower");
        this.devicePower = row.getInt("devicePower");
    }

    @MessageField(name = "rate")
    public int getRate() {
        return rate;
    }

    @MessageField(name = "b_p")
    public int getBuildingPower() {
        return buildingPower;
    }

    @MessageField(name = "t_p")
    public int getTechPower() {
        return techPower;
    }

    @MessageField(name = "h_p")
    public int getHeroPower() {
        return heroPower;
    }

    @MessageField(name = "d_p")
    public int getDevicePower() {
        return devicePower;
    }
}
