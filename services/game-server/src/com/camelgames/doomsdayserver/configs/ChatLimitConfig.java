package com.camelgames.doomsdayserver.configs;

public class ChatLimitConfig {

    private int id;
    private int minLevel;
    private int maxLevel;
    private int count;
    private int cnCount;

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt(0);
        this.minLevel = ConfUtil.getDataLevel(row.getCellByName("minLevel").getInt(0));
        this.maxLevel = ConfUtil.getDataLevel(row.getCellByName("maxLevel").getInt(0));
        this.count = row.getCellByName("count").getInt(0);
        this.cnCount = row.getCellByName("cnCount").getInt(-1);
        if (this.cnCount == -1) {
            this.cnCount = count;
        }
    }

    public int getId() {
        return id;
    }

    public int getMinLevel() {
        return minLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public int getCount() {
        return count;
    }

    public int getCnCount() {
        return cnCount;
    }

}
