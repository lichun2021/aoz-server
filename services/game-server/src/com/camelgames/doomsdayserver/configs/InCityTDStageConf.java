package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityTDStageConf extends MessageBase {
    int lv;
    int needLv;
    int needPoints;
    float bloodAdd;
    float rewardCoe;
    public InCityTDStageConf() {

    }

    public InCityTDStageConf(Row row) {
        this.lv =  row.getCellByName("lv").getInt();
        this.needLv = row.getInt("needLv");
        this.needPoints = row.getInt("needPoints");
        this.bloodAdd = row.getFloat("bloodAdd");
        this.rewardCoe = row.getFloat("rewardsRate");
    }

    @MessageField(name = "lv")
    public int getLv() {
        return lv;
    }

    @MessageField(name = "n_l")
    public int getNeedLv() {
        return needLv;
    }

    @MessageField(name = "n_p")
    public int getNeedPoints() {
        return needPoints;
    }

    @MessageField(name = "b_add")
    public float getBloodAdd() {
        return bloodAdd;
    }

    public float getRewardCoe() {
        return rewardCoe;
    }
    

}
