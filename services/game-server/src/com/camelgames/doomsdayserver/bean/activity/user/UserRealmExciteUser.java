package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "UserRealmExciteUser")
public class UserRealmExciteUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "user_realm_excite_user";

    private long id;
    private long userId;
    private long activityId;
    private int cityLvl;
    private long score;
    private List<Integer> stageIds = Lists.newArrayList();
    private int minTechPower;
    private int minBuildPower;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.cityLvl = rs.getInt("city_lvl");
        this.score = rs.getLong("score");
        this.stageIds = GameUtility.convertStringToList(rs.getString("stage_ids"), Integer.class);
        this.minTechPower = rs.getInt("min_tech_power");
        this.minBuildPower = rs.getInt("min_build_power");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "city_lvl", "score", "stage_ids", "min_tech_power", "min_build_power" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.cityLvl, this.score, GameUtility.convertListToString(this.stageIds), this.minTechPower, this.minBuildPower };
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "score" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getCityLvl() {
        return cityLvl;
    }

    public void setCityLvl(int cityLvl) {
        this.cityLvl = cityLvl;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public List<Integer> getStageIds() {
        return stageIds;
    }

    public void setStageIds(List<Integer> stageIds) {
        this.stageIds = stageIds;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void addScore(long addScore) {
        this.score += addScore;
    }

    public boolean hasFinishStage(long tarVal) {
        return this.score >= tarVal;
    }

    public boolean hasRewardStage(int stageId) {
        return this.stageIds.contains(stageId);
    }

    public void rewardStage(int stageId) {
        this.stageIds.add(stageId);
    }

    public int getMinTechPower() {
        return minTechPower;
    }

    public void setMinTechPower(int minTechPower) {
        this.minTechPower = minTechPower;
    }

    public int getMinBuildPower() {
        return minBuildPower;
    }

    public void setMinBuildPower(int minBuildPower) {
        this.minBuildPower = minBuildPower;
    }

}
