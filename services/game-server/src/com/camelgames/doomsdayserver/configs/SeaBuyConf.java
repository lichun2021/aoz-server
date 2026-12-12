package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class SeaBuyConf extends MessageBase {

    private int id;
    private int gid;
    private int level;
    private int count;
    private int priceGid;
    private int curPrice;
    private int oldPrice;
    private int group;
    private int weight;

    public SeaBuyConf() {

    }

    public void init(Row row) throws Exception {
        this.id = row.getCellByName("id").getInt();
        this.gid = row.getCellByName("gid").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.count = row.getCellByName("count").getInt();

        int type = row.getCellByName("type").getInt(1);
        this.priceGid = type == 1 ? GlobalType.beck.id() : GlobalType.mojo.id();

        if (type == 1) {
            this.priceGid = GlobalType.beck.id();
            this.curPrice = row.getCellByName("beck").getInt(0);
        } else if (type == 2) {
            this.priceGid = GlobalType.mojo.id();
            this.oldPrice = row.getCellByName("Price").getInt(0);
            this.curPrice = row.getCellByName("newPrice").getInt(0);
        } else {
            throw new Exception("sea buy conf error");
        }
        this.group = row.getCellByName("group").getInt(0);
        this.weight = row.getCellByName("weight").getInt(0);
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

    public int getPriceGid() {
        return priceGid;
    }

    public int getCurPrice() {
        return curPrice;
    }

    public int getOldPrice() {
        return oldPrice;
    }

    public int getGroup() {
        return group;
    }

    public int getWeight() {
        return weight;
    }

}
