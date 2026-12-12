package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

public class WeekCardShopConf {

    private int id;
    private int lvl;
    private Reward item;
    private int oldPrice;
    private int newPrice;
    private int maxCnt;

    public WeekCardShopConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.lvl = ConfUtil.getDataLevel(row.getCellByName("lvl").getInt());
        this.item = new Reward(row.getCellByName("gid").getInt(), ConfUtil.getDataLevel(row.getCellByName("level").getInt()), row.getCellByName("count").getInt());
        this.oldPrice = row.getCellByName("oldPrice").getInt();
        this.newPrice = row.getCellByName("newPrice").getInt();
        this.maxCnt = row.getCellByName("maxCnt").getInt();
    }

    public int getId() {
        return id;
    }

    public int getLvl() {
        return lvl;
    }

    public Reward getItem() {
        return item;
    }

    public int getOldPrice() {
        return oldPrice;
    }

    public int getNewPrice() {
        return newPrice;
    }

    public int getMaxCnt() {
        return maxCnt;
    }

}

