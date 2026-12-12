package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@CacheAnnotation(prefix = "user_surprisebox_new_activity")
public class UserSurpriseBoxNewActivity extends UserActivityBasic {


    private static final long serialVersionUID = 9147910480886373076L;
    public static final String EntryTableName = "user_surprisebox_new_activity";

    private boolean openGate;
    private boolean jump;
    private long lastRewardTime;
    private Map<Integer, Map<Integer, Integer>> status = Maps.newHashMap();
    private Map<Integer, Map<Integer, Integer>> count = Maps.newHashMap();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.openGate = rs.getBoolean("open_gate");
        this.jump = rs.getBoolean("jump");
        this.lastRewardTime = rs.getLong("last_reward_time");
        this.status = toMap(GameUtility.convertListStringToMap(rs.getString("status")));
        this.count = toMap(GameUtility.convertListStringToMap(rs.getString("count")));
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "open_gate", "jump", "last_reward_time", "status", "count" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.openGate, this.jump, this.lastRewardTime, GameUtility.convertIntMapToStr(fromMap(this.status)), GameUtility.convertIntMapToStr(fromMap(this.count)) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public boolean isOpenGate() {
        return openGate;
    }

    public void setOpenGate(boolean openGate) {
        this.openGate = openGate;
    }

    public boolean isJump() {
        return jump;
    }

    public void setJump(boolean jump) {
        this.jump = jump;
    }

    public boolean isFinished(int day, int taskId) {
        Map<Integer, Integer> dayTask = status.getOrDefault(day, Maps.newHashMap());
        return dayTask.getOrDefault(taskId, GameEnums.ActivityTaskStatus.unfinished.id()) == GameEnums.ActivityTaskStatus.finished.id();
    }

    public boolean isUnfinished(int day, int taskId) {
        Map<Integer, Integer> dayTask = status.getOrDefault(day, Maps.newHashMap());
        return dayTask.getOrDefault(taskId, GameEnums.ActivityTaskStatus.unfinished.id()) == GameEnums.ActivityTaskStatus.unfinished.id();
    }

    public void addNum(int day, int taskId, int num) {
        Map<Integer, Integer> dayCount = count.get(day);
        if (dayCount == null) {
            dayCount = Maps.newHashMap();
            count.put(day, dayCount);
        }
        Integer oldCount = dayCount.get(taskId);
        if (oldCount == null) {
            oldCount = 0;
        }
        dayCount.put(taskId, oldCount + num);
    }

    public long getLastRewardTime() {
        return lastRewardTime;
    }

    public void setLastRewardTime(long lastRewardTime) {
        this.lastRewardTime = lastRewardTime;
    }

    public void reward(int day, int taskId) {
        Map<Integer, Integer> dayTask = status.get(day);
        if (dayTask == null) {
            dayTask = Maps.newHashMap();
            status.put(day, dayTask);
        }
        dayTask.put(taskId, GameEnums.ActivityTaskStatus.rewarded.id());
    }

    public void finishTask(int day, int taskId) {
        Map<Integer, Integer> dayTask = status.get(day);
        if (dayTask == null) {
            dayTask = Maps.newHashMap();
            status.put(day, dayTask);
        }
        Integer integer = dayTask.get(taskId);
        if (integer == null || integer != GameEnums.ActivityTaskStatus.rewarded.id()) {
            dayTask.put(taskId, GameEnums.ActivityTaskStatus.finished.id());
        }
    }

    public Map<Integer, Map<Integer, Integer>> getCount() {
        return count;
    }

    public Map<Integer, Map<Integer, Integer>> getStatus() {
        return status;
    }

    public void clearData() {
        this.status = Maps.newHashMap();
        this.count = Maps.newHashMap();
    }

    public Map<Integer, Integer> fromMap(Map<Integer, Map<Integer, Integer>> data) {
        Map<Integer, Integer> result = Maps.newHashMap();
        data.forEach((k1, v1) -> {
            v1.forEach((k2, v2) -> {
                int newKey = k2 * 1000 + k1;
                int newValue = v2;
                result.put(newKey, newValue);
            });
        });
        return result;
    }

    public Map<Integer, Map<Integer, Integer>> toMap(Map<Integer, Integer> data) {
        Map<Integer, Map<Integer, Integer>> result = Maps.newHashMap();
        data.forEach((k, v) -> {
            int k1 = k % 1000;
            int k2 = k / 1000;
            if (!result.containsKey(k1)) {
                result.put(k1, new HashMap<>());
            }
            Map<Integer, Integer> subMap = result.get(k1);
            subMap.put(k2, v);
        });
        return result;
    }

}
