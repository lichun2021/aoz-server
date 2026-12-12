package com.camelgames.doomsdayserver.configs;

public class MonthCardShopConf {

    private int id;
    private int gid;
    private int level;
    private int count;
    private int oldPrice;
    private int newPrice;
    private int rate;

    public MonthCardShopConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt(0);
        this.gid = row.getCellByName("gid").getInt(0);
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt(0));
        this.count = row.getCellByName("count").getInt(0);
        this.oldPrice = row.getCellByName("oldPrice").getInt(0);
        this.newPrice = row.getCellByName("newPrice").getInt(0);
        this.rate = row.getCellByName("rate").getInt(0);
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

    public int getOldPrice() {
        return oldPrice;
    }

    public int getNewPrice() {
        return newPrice;
    }

    public int getRate() {
        return rate;
    }

}
