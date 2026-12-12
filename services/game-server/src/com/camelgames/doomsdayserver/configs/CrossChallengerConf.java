package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class CrossChallengerConf extends MessageBase {

    private int id;
    private long min;
    private long max;

    public CrossChallengerConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.min = Long.parseLong(row.getCellByName("min").getString());
        this.max = Long.parseLong(row.getCellByName("max").getString());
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

}
