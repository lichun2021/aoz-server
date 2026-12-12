package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class WorldBossLevelConf extends MessageBase {
    int level;
    int monsterId;
    int rewardDamage;
    List<Reward> damageRewards;
    int power;

    public void init(Row row) {
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        monsterId = row.getCellByName("monsterID").getInt();
        rewardDamage = row.getCellByName("needDamage").getInt();
        damageRewards = ConfUtil.parseRewardStr(row.getCellByName("damageReward").getString());
        power = row.getCellByName("power").getInt(0);
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "gid")
    public int getMonsterId() {
        return monsterId;
    }

    @MessageField(name = "d")
    public int getRewardDamage() {
        return rewardDamage;
    }

    @MessageField(name = "r")
    public List<Reward> getDamageRewards() {
        return damageRewards;
    }

    public int getPower() {
        return power;
    }

}
