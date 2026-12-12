package com.camelgames.doomsdayserver.configs;

public class SeaSellConf2 {

    private int id;
    private int pos;
    private int gid;
    private int level;
    private int count;
    private int zcoin;
    private int quality;

    public void init(Row row) throws Exception {
        this.id = row.getCellByName("id").getInt();
        this.pos = row.getCellByName("pos").getInt(1);
        this.gid = row.getCellByName("gid").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.count = row.getCellByName("count").getInt();
        this.zcoin = row.getCellByName("zcoin").getInt(0);
        this.quality = ConfUtil.getDataLevel(row.getCellByName("quality").getInt(0));
    }

    public int getId() {
        return id;
    }

    public int getPos() {
        return pos;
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

    public int getZcoin() {
        return zcoin;
    }

    public int getQuality() {
        return quality;
    }

}
