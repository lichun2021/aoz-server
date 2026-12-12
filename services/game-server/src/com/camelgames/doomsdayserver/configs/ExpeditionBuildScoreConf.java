package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class ExpeditionBuildScoreConf extends MessageBase {

    int gid;
    int time;
    int realmScore;
    int playerScore;
    int allianceScore;

    public ExpeditionBuildScoreConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.time = row.getCellByName("time").getInt();
        this.realmScore = row.getCellByName("realmScore").getInt();
        this.playerScore = row.getCellByName("playerScore").getInt();
        this.allianceScore = row.getCellByName("allianceScore").getInt();
    }

    public int getGid() {
        return gid;
    }

    public int getTime() {
        return time;
    }

    public int getRealmScore() {
        return realmScore;
    }

    public int getPlayerScore() {
        return playerScore;
    }

    public int getAllianceScore() {
        return allianceScore;
    }

}
