package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceRankConf extends MessageBase {

    private int level;
    private int r4;
    private int r3;
    private int r2;

    public AllianceRankConf() {

    }

    public void init(Row row) {
        this.level = row.getCellByName("level").getInt(0) - 1;
        this.r4 = row.getCellByName("r4").getInt(0);
        this.r3 = row.getCellByName("r3").getInt(0);
        this.r2 = row.getCellByName("r2").getInt(0);
    }

    @MessageField(name = "lvl")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "r4")
    public int getR4() {
        return r4;
    }

    @MessageField(name = "r3")
    public int getR3() {
        return r3;
    }

    @MessageField(name = "r2")
    public int getR2() {
        return r2;
    }

}
