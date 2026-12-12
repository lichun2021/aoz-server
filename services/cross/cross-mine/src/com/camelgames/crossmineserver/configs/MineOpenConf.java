package com.camelgames.crossmineserver.configs;

public class MineOpenConf {
    private int minPlayerCount;
    private int regionId;
    private int level;
    private int count;

    public MineOpenConf(int minPlayerCount, int regionId, int level, int count) {
        this.minPlayerCount = minPlayerCount;
        this.regionId = regionId;
        this.level = level;
        this.count = count;
    }

    public int getMinPlayerCount() {
        return minPlayerCount;
    }

    public int getRegionId() {
        return regionId;
    }

    public int getLevel() {
        return level;
    }

    public int getCount() {
        return count;
    }

}
