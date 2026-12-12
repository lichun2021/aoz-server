package com.camelgames.doomsdayserver.configs;

public class WorldMissionRatioConf {
    private int taskStage;
    private int cityLevel;
    private int min;
    private int max;
    private double ratio;
    private float reward;

    public WorldMissionRatioConf() {

    }

    public void init(Row row) {
        this.taskStage = ConfUtil.getDataLevel(row.getInt("taskStage"));
        this.cityLevel = ConfUtil.getDataLevel(row.getInt("buildLv"));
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

    public double getRatio() {
        return ratio;
    }

    public float getReward() {
        return reward;
    }

    public int getTaskStage() {
        return taskStage;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    @Override
    public String toString() {
        return "taskStage=" + taskStage + ", cityLevel=" + cityLevel + ", min=" + min + ",max=" + max + ",ratio" + ratio + ",reward=" + reward;
    }

}
