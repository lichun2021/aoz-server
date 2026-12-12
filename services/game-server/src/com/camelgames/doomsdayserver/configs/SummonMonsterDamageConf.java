package com.camelgames.doomsdayserver.configs;

public class SummonMonsterDamageConf {

    int gid;
    int level;
    int minDamage;
    int rewardCount;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        minDamage = row.getCellByName("minDamage").getInt();
        rewardCount = row.getCellByName("rewardCount").getInt();
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getMinDamage() {
        return minDamage;
    }

    public int getRewardCount() {
        return rewardCount;
    }

}
