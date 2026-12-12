package com.camelgames.doomsdayserver.expeditionwar.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "expedition_war_prepare_game")
public class ExpeditionWarPrepareGame extends EntryObject implements SqlObject {

    public static final String EntryTableName = "expedition_war_prepare_game";
    private static final long serialVersionUID = 8824813074225103952L;

    private long id;

    private long activityId;
    private long warId;
    private long seasonIdx;
    private long loopIdx;
    private ExpeditionEnums.ExpeditionWarType warType;
    private boolean prepareRewardFinish;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.warId = rs.getLong("war_id");
        this.seasonIdx = rs.getLong("season_idx");
        this.loopIdx = rs.getLong("loop_idx");
        this.warType = IdEnum.get(ExpeditionEnums.ExpeditionWarType.class, rs.getInt("war_type"));
        this.prepareRewardFinish = rs.getBoolean("prepare_reward_finish");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "war_id", "season_idx", "loop_idx", "war_type", "prepare_reward_finish" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.activityId, this.warId, this.seasonIdx, this.loopIdx, this.warType.id(), this.prepareRewardFinish };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.activityId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "activity_id" };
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
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public long getLoopIdx() {
        return loopIdx;
    }

    public void setLoopIdx(long loopIdx) {
        this.loopIdx = loopIdx;
    }

    public ExpeditionEnums.ExpeditionWarType getWarType() {
        return warType;
    }

    public void setWarType(ExpeditionEnums.ExpeditionWarType warType) {
        this.warType = warType;
    }

    public boolean isPrepareRewardFinish() {
        return prepareRewardFinish;
    }

    public void setPrepareRewardFinish(boolean prepareRewardFinish) {
        this.prepareRewardFinish = prepareRewardFinish;
    }
}
