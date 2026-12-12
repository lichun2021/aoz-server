package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class CrossKingdomWarXpConf extends MessageBase {

    private int id;
    private long min;
    private long max;
    private int xp;

    public CrossKingdomWarXpConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.min = row.getCellByName("min").getLong();
        this.max = row.getCellByName("max").getLong();
        this.xp = row.getCellByName("xp").getInt();
    }

    public int getId() {
        return id;
    }

    public long getMin() {
        return min;
    }

    public long getMax() {
        return max;
    }

    public int getXp() {
        return xp;
    }

}
