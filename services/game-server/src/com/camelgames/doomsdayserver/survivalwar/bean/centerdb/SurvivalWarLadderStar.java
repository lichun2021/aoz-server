package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "survial_war_ladder_star_")
public class SurvivalWarLadderStar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survial_war_ladder_star";

    private long id;
    private long confId;
    private long allianceId;
    private int serverId;
    private int ladderRank; // 阶段
    private int ladderStar; // 星级
    private long rewardTime; // 发奖时间
    private long warId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.confId = rs.getLong("conf_id");
        this.allianceId = rs.getLong("alliance_id");
        this.serverId = rs.getInt("server_id");
        this.ladderRank = rs.getInt("ladder_rank");
        this.ladderStar = rs.getInt("ladder_star");
        this.rewardTime = rs.getLong("reward_time");
        this.warId = rs.getLong("war_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "conf_id", "server_id", "ladder_rank", "ladder_star", "reward_time", "war_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.confId, this.serverId, this.ladderRank, this.ladderStar, this.rewardTime, this.warId };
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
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

    public long getConfId() {
        return confId;
    }

    public void setConfId(long confId) {
        this.confId = confId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getLadderRank() {
        return ladderRank;
    }

    public void setLadderRank(int ladderRank) {
        this.ladderRank = ladderRank;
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

    public int getLadderStar() {
        return ladderStar;
    }

    public void setLadderStar(int ladderStar) {
        this.ladderStar = ladderStar;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

}
