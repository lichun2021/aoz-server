package com.camelgames.doomsdayserver.configs;

public class LegendWarKillConf {

    private int gid;
    private int type;
    private int level;
    private int score;

    public LegendWarKillConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.type = row.getCellByName("type").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.score = row.getCellByName("score").getInt();
    }

    public int getGid() {
        return gid;
    }

    public int getType() {
        return type;
    }

    public int getLevel() {
        return level;
    }

    public int getScore() {
        return score;
    }

}