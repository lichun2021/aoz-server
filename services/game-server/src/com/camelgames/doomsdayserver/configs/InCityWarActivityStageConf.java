package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityWarActivityStageConf extends MessageBase {
    int lv;
    int needLv;
    int needPoints;
    int needWeaponLv;
    int cdTime;

    public InCityWarActivityStageConf() {

    }

    public InCityWarActivityStageConf(Row row) {
        this.lv = row.getCellByName("lv").getInt();
        this.needLv = row.getInt("needLv");
        this.needPoints = row.getInt("needPoints");
        this.needWeaponLv = row.getInt("needWeaponLv");
        this.cdTime = row.getInt("CD");
    }

    @MessageField(name = "lv", comments = "关卡")
    public int getLv() {
        return lv;
    }

    @MessageField(name = "n_l", comments = "前置关卡")
    public int getNeedLv() {
        return needLv;
    }

    @MessageField(name = "n_p", comments = "开启分数")
    public int getNeedPoints() {
        return needPoints;
    }

    @MessageField(name = "n_w_lv", comments = "炮塔等级")
    public int getNeedWeaponLv() {
        return needWeaponLv;
    }

    public int getCdTime() {
        return cdTime;
    }
}
