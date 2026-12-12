package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class TowerDefenceEndlessWarningConf extends MessageBase {
    int power;
    int score;

    public TowerDefenceEndlessWarningConf() {

    }

    public TowerDefenceEndlessWarningConf(Row row) {
        power = row.getInt("power");
        score = row.getInt("point");
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
