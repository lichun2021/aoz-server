package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "expedition_war_flag_alliance_")
public class ExpeditionWarFlagAlliance extends ExpeditionWarFlag {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "expedition_war_flag_alliance";

    protected long allianceId;
    private int rankTip;// 每轮战斗结束后联盟排名奖励

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
        this.rankTip = rs.getInt("rank_tip");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "server_id", "war_id", "activity_id", "season_idx", "loop_idx", "war_type", "score1", "score2", "score3", "rank_tip" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.serverId, this.warId, this.activityId, this.seasonIdx, this.loopIdx, this.warType.id(), this.score1, this.score2, this.score3,
                this.rankTip };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getRankTip() {
        return rankTip;
    }

    public void setRankTip(int rankTip) {
        this.rankTip = rankTip;
    }

}
