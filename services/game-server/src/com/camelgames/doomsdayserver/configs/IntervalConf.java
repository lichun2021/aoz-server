package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class IntervalConf extends MessageBase {

    private int id;
    private String desc;
    private long min;
    private long max;

    public IntervalConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.desc = row.getCellByName("desc").getString();
        this.min = row.getCellByName("min").getLong();
        this.max = row.getCellByName("max").getLong();
    }

    public int getId() {
        return id;
    }

    public String getDesc() {
        return desc;
    }

    public long getMin() {
        return min;
    }

    public long getMax() {
        return max;
    }

}
