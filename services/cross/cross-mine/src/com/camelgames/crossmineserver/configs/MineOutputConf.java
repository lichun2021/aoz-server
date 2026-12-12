package com.camelgames.crossmineserver.configs;

public class MineOutputConf {
    private int outputCount;
    private int regionId;
    private int level;

    public MineOutputConf(int output, int regionId, int level) {
        this.regionId = regionId;
        this.level = level;
        this.outputCount = output;
    }

    public int getOutputCount() {
        return outputCount;
    }

    public int getRegionId() {
        return regionId;
    }

    public int getLevel() {
        return level;
    }

    public int computeOutputCount(int timeInSecond) {
        //向上取整的模拟代码实现，做一个int->long转换是怕超过限制
        long result = ((long) outputCount * timeInSecond - 1) / 3600 + 1;
        return Math.max(1, (int) result);
    }

}
