package com.camelgames.robot.configs;

import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceBuildingCarnivalConf extends MessageBase {
    private int gid;
    private int level;
    private int point;
    private int rate;
    private int troopLimit;
    private String text;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        point = row.getCellByName("point").getInt();
        rate = row.getCellByName("rate").getInt();
        troopLimit = row.getCellByName("troop").getInt();
        text = row.getCellByName("text").getString();
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "p")
    public int getPoint() {
        return point;
    }

    @MessageField(name = "r")
    public int getRate() {
        return rate;
    }

    @MessageField(name = "t_l")
    public int getTroopLimit() {
        return troopLimit;
    }

    @MessageField(name = "t")
    public String getText() {
        return text;
    }

}

