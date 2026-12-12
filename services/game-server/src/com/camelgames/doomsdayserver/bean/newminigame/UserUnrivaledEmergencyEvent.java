package com.camelgames.doomsdayserver.bean.newminigame;

import com.camelgames.doomsdayserver.GameEnums.UnrivaledEmergencyRewardStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;

@CacheAnnotation(prefix = "user_unrivaled_emergency_event")
public class UserUnrivaledEmergencyEvent extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -2602998382810768203L;
    public static final String EntryTableName = "user_unrivaled_emergency_event";

    private long userId;
    private int currentEventId;
    private Map<Integer, Integer> eventStatus = Maps.newHashMap(); // 记录已通关和已领奖的

    private Set<Integer> eventAccumulateRewardStatus = Sets.newHashSet();
    private long lastRefreshTime;
    private int leftCount;
    private long lastCountResetTime;
    private boolean isRunning;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.currentEventId = rs.getInt("current_event_id");
        this.eventStatus = GameUtility.convertListStringToMap(rs.getString("event_status"));
        this.eventAccumulateRewardStatus = GameUtility.convertStringToSet(rs.getString("event_accumulate_reward"), Integer.class);
        this.lastRefreshTime = rs.getLong("last_refresh_time");
        this.leftCount = rs.getInt("left_count");
        this.lastCountResetTime = rs.getLong("last_count_reset_time");
        this.isRunning = rs.getBoolean("is_running");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "current_event_id", "event_status", "event_accumulate_reward", "last_refresh_time", "left_count", "last_count_reset_time", "is_running" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.currentEventId, GameUtility.convertIntMapToStr(this.eventStatus), GameUtility.convertListToString(this.eventAccumulateRewardStatus), this.lastRefreshTime, this.leftCount, this.lastCountResetTime, this.isRunning };
    }

    @Override
    public boolean isArrayElement() {
        return false;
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
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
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
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getEventStatus() {
        return eventStatus;
    }

    public void setEventStatus(Map<Integer, Integer> eventStatus) {
        this.eventStatus = eventStatus;
    }

    public int getCurrentEventId() {
        return currentEventId;
    }

    public void setCurrentEventId(int currentEventId) {
        this.currentEventId = currentEventId;
    }

    public void finishCurrentEvent() {
        this.eventStatus.put(this.currentEventId, UnrivaledEmergencyRewardStatus.CanReward.id());
    }

    public void rewardCurrentEvent(int eventId) {
        this.eventStatus.put(eventId, UnrivaledEmergencyRewardStatus.HaveRewarded.id());
    }

    public void rewardAccumulateEvent(int count) {
        this.eventAccumulateRewardStatus.add(count);
    }

    public long getLastRefreshTime() {
        return lastRefreshTime;
    }

    public void setLastRefreshTime(long lastRefreshTime) {
        this.lastRefreshTime = lastRefreshTime;
    }

    public Set<Integer> getEventAccumulateRewardStatus() {
        return eventAccumulateRewardStatus;
    }

    public boolean currentFinished() {
        return eventStatus.containsKey(currentEventId);
    }

    public int getLeftCount() {
        return leftCount;
    }

    public void setLeftCount(int leftCount) {
        this.leftCount = leftCount;
    }

    public long getLastCountResetTime() {
        return lastCountResetTime;
    }

    public void setLastCountResetTime(long lastCountResetTime) {
        this.lastCountResetTime = lastCountResetTime;
    }

    public void setEventAccumulateRewardStatus(Set<Integer> eventAccumulateRewardStatus) {
        this.eventAccumulateRewardStatus = eventAccumulateRewardStatus;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void setRunning(boolean running) {
        isRunning = running;
    }
}