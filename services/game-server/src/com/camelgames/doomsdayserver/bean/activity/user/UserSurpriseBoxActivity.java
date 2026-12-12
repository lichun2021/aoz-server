package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "user_suraprisebox_activity")
public class UserSurpriseBoxActivity extends UserActivityBasic {

    private static final long serialVersionUID = 7666826285918182162L;
    public static final String EntryTableName = "user_surprisebox_activity";

    private boolean openGate;
    private boolean jump;
    private Map<Integer, Integer> status = Maps.newHashMap();
    private Map<Integer, Integer> count = Maps.newHashMap();
    private boolean finish;
    private int finishTime;
    private long lastPopTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.openGate = rs.getBoolean("open_gate");
        this.jump = rs.getBoolean("jump");
        this.status = GameUtility.convertListStringToMap(rs.getString("status"));
        this.count = GameUtility.convertListStringToMap(rs.getString("count"));
        this.finish = rs.getBoolean("finish");
        this.finishTime = rs.getInt("finish_time");
        this.lastPopTime = rs.getLong("last_pop_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "open_gate", "jump", "status", "count", "finish", "finish_time", "last_pop_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.openGate, this.jump, GameUtility.convertIntMapToStr(this.status), GameUtility.convertIntMapToStr(this.count), finish, finishTime, lastPopTime };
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

    public Map<Integer, Integer> getStatus() {
        return status;
    }

    public Map<Integer, Integer> getCount() {
        return count;
    }

    public long getLastPopTime() {
        return lastPopTime;
    }

    public void setLastPopTime(long lastPopTime) {
        this.lastPopTime = lastPopTime;
    }

    public void addNum(int taskId, int num) {
        int oldCount = count.getOrDefault(taskId, 0);
        count.put(taskId, oldCount + num);
    }

    public boolean isFinished(int taskId) {
        return status.getOrDefault(taskId, GameEnums.ActivityTaskStatus.unfinished.id()) == GameEnums.ActivityTaskStatus.finished.id();
    }

    public boolean isUnfinished(int taskId) {
        return status.getOrDefault(taskId, GameEnums.ActivityTaskStatus.unfinished.id()) == GameEnums.ActivityTaskStatus.unfinished.id();
    }

    public void reward(int taskId) {
        this.status.put(taskId, GameEnums.ActivityTaskStatus.rewarded.id());
    }

    public void finishTask(int taskId) {
        if (status.getOrDefault(taskId, GameEnums.ActivityTaskStatus.unfinished.id()) != GameEnums.ActivityTaskStatus.rewarded.id()) {
            status.put(taskId, GameEnums.ActivityTaskStatus.finished.id());
        }
    }

    public void clearData() {
        this.status = Maps.newHashMap();
        this.count = Maps.newHashMap();
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }
}
