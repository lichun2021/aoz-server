package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;

public class ExpeditionRealmScoreConf {

    int rank;
    int preScore;
    int semiScore;
    int finalScore;

    public ExpeditionRealmScoreConf() {

    }

    public void init(Row row) {
        rank = row.getCellByName("rank").getInt(0);
        preScore = row.getCellByName("preScore").getInt(0);
        semiScore = row.getCellByName("semiScore").getInt(0);
        finalScore = row.getCellByName("finalScore").getInt(0);
    }

    public int getRank() {
        return rank;
    }

    public int getScore(ExpeditionWarType warType) {
        switch (warType) {
        case Preseason:
            return preScore;
        case Semi:
            return semiScore;
        case Finals:
            return finalScore;
        }
        return 0;
    }

}
