package com.camelgames.doomsdayserver.configs;

public class AllianceMissionRatioConf {

    private int min;
    private int max;
    private float ratio;
    private float reward;

    public AllianceMissionRatioConf() {

    }

    public void init(Row row) {
        this.min = row.getCellByName("min").getInt();
        this.max = row.getCellByName("max").getInt();
        this.ratio = row.getCellByName("ratio").getFloat();
        this.reward = row.getCellByName("reward").getFloat();
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public float getRatio() {
        return ratio;
    }

    public float getReward() {
        return reward;
    }

}
