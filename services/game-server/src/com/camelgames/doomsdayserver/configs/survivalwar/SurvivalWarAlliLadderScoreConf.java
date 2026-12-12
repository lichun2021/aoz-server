package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class SurvivalWarAlliLadderScoreConf extends MessageBase {

    private int rank;
    private int score;
    private float matchRate;

    public SurvivalWarAlliLadderScoreConf() {
    }

    public void init(Row row) {
        this.rank = row.getCellByName("ind").getInt();
        this.score = row.getCellByName("rank").getInt();
        this.matchRate = row.getCellByName("match").getFloat();
    }

    @MessageField(name = "rank")
    public int getRank() {
        return rank;
    }

    @MessageField(name = "score")
    public int getScore() {
        return score;
    }

    @MessageField(name = "match")
    public float getMatchRate() {
        return matchRate;
    }

}