package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

import java.util.List;

public class RoyalWarStageConf extends MessageBase {
    int stage;
    int stageDuration;
    int shieldDuration;
    List<Integer> airdropTime;
    boolean canReinforce; // 是否能协防
    boolean canAttackSameServer; // 是否能攻击同服
    boolean canAttackAlly;
    int npcActCount;
    String npcPool;
    int cureLimit;
    int rank;
    long score;
    List<Integer> refreshInterval;
    float scoreBuff;

    public void init(Row row) {
        stage = row.getInt("stage");
        stageDuration = (int) (row.getInt("stageMinute") * Time.Minute / Time.Second);
        shieldDuration = row.getInt("shieldSecond");
        airdropTime = GameUtility.convertStringToList(row.getString("airdropMinute"), Integer.class);
        canReinforce = row.getInt("canHelp") == 1;
        canAttackSameServer = row.getInt("attackOther") == 1;
        canAttackAlly = row.getInt("attackAlly") == 1;
        npcActCount = row.getInt("npcActCount");
        npcPool = row.getString("npcActPool");
        cureLimit = row.getInt("cureLimit");
        rank = row.getInt("rank", 0);
        score = Long.valueOf(row.getString("score", "0"));
        refreshInterval = GameUtility.convertStringToList(row.getString("npcActMinute"), Integer.class);
        scoreBuff = row.getFloat("scorebuff");
    }

    @MessageField(name = "s")
    public int getStage() {
        return stage;
    }

    @MessageField(name = "d")
    public int getStageDuration() {
        return stageDuration;
    }

    @MessageField(name = "shd_d")
    public int getShieldDuration() {
        return shieldDuration;
    }

    @MessageField(name = "air_dt")
    public List<Integer> getAirdropTime() {
        return airdropTime;
    }

    @MessageField(name = "b_rf")
    public boolean isCanReinforce() {
        return canReinforce;
    }

    @MessageField(name = "b_atk_s")
    public boolean isCanAttackSameServer() {
        return canAttackSameServer;
    }

    @MessageField(name = "b_atk_ally")
    public boolean isCanAttackAlly() {
        return canAttackAlly;
    }

    public int getNpcActCount() {
        return npcActCount;
    }

    public String getNpcPool() {
        return npcPool;
    }

    @MessageField(name = "cl")
    public int getCureLimit() {
        return cureLimit;
    }

    @MessageField(name = "up_r")
    public int getRank() {
        return rank;
    }

    @MessageField(name = "up_s")
    public long getScore() {
        return score;
    }

    public List<Integer> getRefreshInterval() {
        return refreshInterval;
    }

    @MessageField(name = "s_b")
    public float getScoreBuff() {
        return scoreBuff;
    }
}
