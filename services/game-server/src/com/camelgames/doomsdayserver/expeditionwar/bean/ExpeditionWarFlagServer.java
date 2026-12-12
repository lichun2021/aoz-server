package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "expedition_war_flag_server_")
public class ExpeditionWarFlagServer extends ExpeditionWarFlag {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "expedition_war_flag_server";

    private int matchTip;
    private int startTip; // 每轮战斗开始前提醒
    private int endTip; // 每轮战斗结束后奖励
    private int battle1Tip; // 第一场战斗开始前提醒
    private int reward1Tip;// 第一场战斗结束后奖励
    private int battle2Tip;// 第二场战斗开始前提醒
    private int reward2Tip;// 第二场战斗结束后奖励
    private int battle3Tip;// 第三场战斗开始前提醒
    private int reward3Tip;// 第三场战斗结束后奖励
    /**
     * 这个字段比较重要,主要是为了保证所有的参与本赛季的服务器,都能通过getCurrentWar取到当前正在战斗的war
     * 对于未进入初赛,决赛的服务器,noUse = true
     */
    private boolean noUse = false;
    private int kingTip; // 重新任命国王和补发王国礼包
    private int warScore = 0;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.matchTip = rs.getInt("match_tip");
        this.startTip = rs.getInt("start_tip");
        this.endTip = rs.getInt("end_tip");
        this.battle1Tip = rs.getInt("battle1_tip");
        this.reward1Tip = rs.getInt("reward1_tip");
        this.battle2Tip = rs.getInt("battle2_tip");
        this.reward2Tip = rs.getInt("reward2_tip");
        this.battle3Tip = rs.getInt("battle3_tip");
        this.reward3Tip = rs.getInt("reward3_tip");
        this.noUse = rs.getBoolean("no_use");
        this.kingTip = rs.getInt("king_tip");
        this.warScore = rs.getInt("war_score");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "server_id", "war_id", "activity_id", "season_idx", "loop_idx", "war_type", "score1", "score2", "score3", "match_tip", "start_tip", "end_tip", "battle1_tip",
                "reward1_tip", "battle2_tip", "reward2_tip", "battle3_tip", "reward3_tip", "no_use", "king_tip", "war_score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.serverId, this.warId, this.activityId, this.seasonIdx, this.loopIdx, this.warType.id(), this.score1, this.score2, this.score3, this.matchTip, this.startTip,
                this.endTip, this.battle1Tip, this.reward1Tip, this.battle2Tip, this.reward2Tip, this.battle3Tip, this.reward3Tip, this.noUse, this.kingTip, this.warScore };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "war_id" };
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.warId };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "score1", "score2", "score3", "match_tip", "start_tip", "end_tip", "battle1_tip", "reward1_tip", "battle2_tip", "reward2_tip", "battle3_tip", "reward3_tip", "king_tip",
                "war_score" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getMatchTip() {
        return matchTip;
    }

    public void setMatchTip(int matchTip) {
        this.matchTip = matchTip;
    }

    public int getStartTip() {
        return startTip;
    }

    public void setStartTip(int startTip) {
        this.startTip = startTip;
    }

    public int getEndTip() {
        return endTip;
    }

    public void setEndTip(int endTip) {
        this.endTip = endTip;
    }

    public int getBattle1Tip() {
        return battle1Tip;
    }

    public void setBattle1Tip(int battle1Tip) {
        this.battle1Tip = battle1Tip;
    }

    public int getReward1Tip() {
        return reward1Tip;
    }

    public void setReward1Tip(int reward1Tip) {
        this.reward1Tip = reward1Tip;
    }

    public int getBattle2Tip() {
        return battle2Tip;
    }

    public void setBattle2Tip(int battle2Tip) {
        this.battle2Tip = battle2Tip;
    }

    public int getReward2Tip() {
        return reward2Tip;
    }

    public void setReward2Tip(int reward2Tip) {
        this.reward2Tip = reward2Tip;
    }

    public int getBattle3Tip() {
        return battle3Tip;
    }

    public void setBattle3Tip(int battle3Tip) {
        this.battle3Tip = battle3Tip;
    }

    public int getReward3Tip() {
        return reward3Tip;
    }

    public void setReward3Tip(int reward3Tip) {
        this.reward3Tip = reward3Tip;
    }

    public boolean isNoUse() {
        return noUse;
    }

    public void setNoUse(boolean noUse) {
        this.noUse = noUse;
    }

    public void setBattleTip(int battleIdx) {
        if (battleIdx == 1) {
            this.battle1Tip = 1;
        } else if (battleIdx == 2) {
            this.battle2Tip = 1;
        } else if (battleIdx == 3) {
            this.battle3Tip = 1;
        }
    }

    public void setRewardTip(int battleIdx) {
        if (battleIdx == 1) {
            this.reward1Tip = 1;
        } else if (battleIdx == 2) {
            this.reward2Tip = 1;
        } else if (battleIdx == 3) {
            this.reward3Tip = 1;
        }
    }

    public int getKingTip() {
        return kingTip;
    }

    public void setKingTip(int kingTip) {
        this.kingTip = kingTip;
    }

    public int getWarScore() {
        return warScore;
    }

    public void setWarScore(int warScore) {
        this.warScore = warScore;
    }

}
