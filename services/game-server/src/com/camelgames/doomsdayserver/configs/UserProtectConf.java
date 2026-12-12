package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;

public class UserProtectConf extends MessageBase {

    private int id;
    private int type;
    private int minLvl;
    private int maxLvl;
    private int duration;
    private int targetCount;
    private List<Reward> compensationItems;
    private float resCoefficient;
    private float curCoefficient;
    private int compensationTimes;
    private int reparationPower;

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.type = row.getCellByName("type").getInt();
        this.minLvl = ConfUtil.getDataLevel(row.getCellByName("minLvl").getInt());
        this.maxLvl = ConfUtil.getDataLevel(row.getCellByName("maxLvl").getInt());
        this.duration = row.getCellByName("duration").getInt();
        this.targetCount = row.getCellByName("targetCount").getInt();
        this.compensationItems = ConfUtil.parseRewardStr(row.getCellByName("compensationItems").getString());
        this.resCoefficient = row.getCellByName("resCoefficient").getFloat();
        this.curCoefficient = row.getCellByName("curCoefficient").getFloat();
        this.compensationTimes = row.getCellByName("compensationTimes").getInt();
        this.reparationPower = row.getCellByName("reparationPower").getInt();
    }

    public int getId() {
        return id;
    }

    public int getMinLvl() {
        return minLvl;
    }

    public int getMaxLvl() {
        return maxLvl;
    }

    public int getDuration() {
        return duration;
    }

    public int getTargetCount() {
        return targetCount;
    }

    public List<Reward> getCompensationItems() {
        return compensationItems;
    }

    public float getResCoefficient() {
        return resCoefficient;
    }

    public float getCurCoefficient() {
        return curCoefficient;
    }

    public int getCompensationTimes() {
        return compensationTimes;
    }

    public int getType() {
        return type;
    }

    public int getReparationPower() {
        return reparationPower;
    }

}
