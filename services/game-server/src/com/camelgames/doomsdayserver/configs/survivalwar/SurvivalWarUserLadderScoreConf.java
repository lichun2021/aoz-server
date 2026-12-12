package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class SurvivalWarUserLadderScoreConf extends MessageBase {

    private int min;
    private int max;
    private int score;

    public SurvivalWarUserLadderScoreConf() {

    }

    public void init(Row row) {
        String[] ind = row.getString("ind").split(",");
        this.min = Integer.parseInt(ind[0]);
        this.max = Integer.parseInt(ind[1]);
        this.score = row.getInt("rank");
    }

    @MessageField(name = "min")
    public int getMin() {
        return min;
    }

    @MessageField(name = "max")
    public int getMax() {
        return max;
    }

    @MessageField(name = "s")
    public int getScore() {
        return score;
    }

}