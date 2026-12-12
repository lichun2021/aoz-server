package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class CrossIntervalConf extends MessageBase {

    private int id;
    private long min;
    private long max;
    private int score;

    public CrossIntervalConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.min = Long.parseLong(row.getCellByName("min").getString());
        this.max = Long.parseLong(row.getCellByName("max").getString());
        this.score = row.getCellByName("score").getInt();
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

    public int getScore() {
        return score;
    }

}
