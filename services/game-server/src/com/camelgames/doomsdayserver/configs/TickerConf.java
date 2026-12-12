package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TickerConf extends MessageBase {

    private int type;
    private String content;
    private int playTimes;
    private int timesCD;

    public void init(Row row) {
        this.type = row.getCellByName("type").getInt();
        this.playTimes = row.getCellByName("playTimes").getInt();
        this.timesCD = row.getCellByName("timesCD").getInt();
        this.content = row.getCellByName("content").getString();
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "pt")
    public int getPlayTimes() {
        return playTimes;
    }

    @MessageField(name = "cd")
    public int getTimesCD() {
        return timesCD;
    }

    @MessageField(name = "c")
    public String getContent() {
        return content;
    }

}
