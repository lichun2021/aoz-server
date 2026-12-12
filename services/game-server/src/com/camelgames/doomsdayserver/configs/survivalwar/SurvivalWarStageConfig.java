package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class SurvivalWarStageConfig extends MessageBase{
    private int stage;
    private int openLevel;
    private int duration;

    public void init(Row row) {
        stage = row.getInt("stage");
        openLevel = row.getInt("lv");
        duration = row.getInt("stageMinute");
    }

    @MessageField(name = "stage")
    public int getStage() {
        return stage;
    }

    @MessageField(name = "o_lv")
    public int getOpenLevel() {
        return openLevel;
    }

    @MessageField(name = "dur")
    public int getDuration() {
        return duration;
    }
}
