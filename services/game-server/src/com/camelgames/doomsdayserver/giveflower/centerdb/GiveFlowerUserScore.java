package com.camelgames.doomsdayserver.giveflower.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "give_flower_user_score")
public class GiveFlowerUserScore extends EntryObject implements SqlObject {

    public static final String EntryTableName = "give_flower_user_score";
    private transient Object[] oldColumnValue;
    private long id;
    private long userId;
    private long activityId;
    private int groupId;
    private int freeScore; // 单独记录从免费爱心获得的分数
    private int flowerScore;
    private long flowerRefreshTime;
    private int giveFlowerScore;
    private long giveFlowerRefreshTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.groupId = rs.getInt("group_id");
        this.freeScore = rs.getInt("free_score");
        this.flowerScore = rs.getInt("flower_score");
        this.flowerRefreshTime = rs.getLong("flower_refresh_time");
        this.giveFlowerScore = rs.getInt("give_flower_score");
        this.giveFlowerRefreshTime = rs.getLong("give_flower_refresh_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "group_id", "free_score", "flower_score", "flower_refresh_time", "give_flower_score", "give_flower_refresh_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.groupId, this.freeScore, this.flowerScore, this.flowerRefreshTime, this.giveFlowerScore, this.giveFlowerRefreshTime };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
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
    public String getEntryObjectIdColunm() {
        return "id";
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
        return new String[] { "flower_score", "give_flower_score" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getFreeScore() {
        return freeScore;
    }

    public void setFreeScore(int freeScore) {
        this.freeScore = freeScore;
    }

    public int getFlowerScore() {
        return flowerScore;
    }

    public long getFlowerRefreshTime() {
        return flowerRefreshTime;
    }

    public int getGiveFlowerScore() {
        return giveFlowerScore;
    }

    public long getGiveFlowerRefreshTime() {
        return giveFlowerRefreshTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public void setFlowerScore(int flowerScore) {
        this.flowerScore = flowerScore;
    }

    public void setFlowerRefreshTime(long flowerRefreshTime) {
        this.flowerRefreshTime = flowerRefreshTime;
    }

    public void setGiveFlowerScore(int giveFlowerScore) {
        this.giveFlowerScore = giveFlowerScore;
    }

    public void setGiveFlowerRefreshTime(long giveFlowerRefreshTime) {
        this.giveFlowerRefreshTime = giveFlowerRefreshTime;
    }
}