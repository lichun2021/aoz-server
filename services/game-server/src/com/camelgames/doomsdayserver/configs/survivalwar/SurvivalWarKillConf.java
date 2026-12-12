package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class SurvivalWarKillConf extends MessageBase{

    private int level;
    private float score;

    public SurvivalWarKillConf() {

    }

    public void init(Row row) {
        this.level = ConfUtil.getDataLevel(row.getCellByName("lv").getInt());
        this.score = row.getCellByName("points").getFloat();
    }


    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "sc")
    public float getScore() {
        return score;
    }

}