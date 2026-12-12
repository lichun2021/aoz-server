package com.camelgames.doomsdayserver.configs;

public class DeviceXpConf {
    private int type;
    private int xp;

    public DeviceXpConf() {

    }

    public void init(Row row) {
        this.type = row.getCellByName("type").getInt(0);
        this.xp = row.getCellByName("xp").getInt(0);
    }

    public int getType() {
        return type;
    }

    public int getXp() {
        return xp;
    }
}
