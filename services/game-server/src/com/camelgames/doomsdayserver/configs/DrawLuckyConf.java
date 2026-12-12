package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class DrawLuckyConf extends MessageBase {

    private int id;
    private int gid;
    private int level;
    private int count;
    private int group;
    private int weight;

    public DrawLuckyConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.gid = row.getCellByName("gid").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.count = row.getCellByName("count").getInt();
        this.group = row.getCellByName("group").getInt();

        Cell cell = row.getCellByName("weight");
        this.weight = cell != Cell.Null ? cell.getInt(100) : 100;
    }

    public int getId() {
        return id;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getCount() {
        return count;
    }

    public int getGroup() {
        return group;
    }

    public int getWeight() {
        return weight;
    }

}
