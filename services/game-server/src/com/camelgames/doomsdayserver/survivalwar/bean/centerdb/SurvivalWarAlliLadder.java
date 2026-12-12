package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "survival_war_alli_ladder_")
public class SurvivalWarAlliLadder extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_alli_ladder";

    private long id;
    private long activityId;
    private long allianceId;
    private int serverId;
    // 段位分增加之前积分
    private int beforeLadderXp;
    // 赛季积分
    private int ladderXp;
    // 赛季
    private int seasonIdx;
    // 赛季奖励发送时间
    private long rewardTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.allianceId = rs.getLong("alliance_id");
        this.serverId = rs.getInt("server_id");
        this.beforeLadderXp = rs.getInt("before_ladder_xp");
        this.ladderXp = rs.getInt("ladder_xp");
        this.seasonIdx = rs.getInt("season_idx");
        this.rewardTime = rs.getLong("reward_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "alliance_id", "activity_id", "server_id", "before_ladder_xp", "ladder_xp", "season_idx", "reward_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {this.id, this.allianceId, this.activityId, this.serverId, this.beforeLadderXp, this.ladderXp, this.seasonIdx, this.rewardTime};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] {"alliance_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] {allianceId};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }


    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getBeforeLadderXp() {
        return beforeLadderXp;
    }

    public void setBeforeLadderXp(int beforeLadderXp) {
        this.beforeLadderXp = beforeLadderXp;
    }

    public int getLadderXp() {
        return ladderXp;
    }

    public void setLadderXp(int ladderXp) {
        this.ladderXp = ladderXp;
    }

    public void addLadderXp(int xp) {
        this.ladderXp += xp;
    }

    public int getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(int seasonIdx) {
        this.seasonIdx = seasonIdx;
    }
}
