package com.camelgames.doomsdayserver.buildActivity.bean.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "build_act_server_")
public class BuildActServer extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "build_act_server";

    private long id;
    private long activityId;
    private int serverId;
    private boolean personalRankReward;
    private boolean taskReward;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.serverId = rs.getInt("server_id");
        this.personalRankReward = rs.getBoolean("personal_rank_reward");
        this.taskReward = rs.getBoolean("task_reward");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "server_id", "personal_rank_reward", "task_reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, activityId, serverId, personalRankReward, taskReward };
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
        return new String[] { "activity_id" };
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
        return new long[] { this.activityId };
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

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public boolean isPersonalRankReward() {
        return personalRankReward;
    }

    public void setPersonalRankReward(boolean personalRankReward) {
        this.personalRankReward = personalRankReward;
    }

    public boolean isTaskReward() {
        return taskReward;
    }

    public void setTaskReward(boolean taskReward) {
        this.taskReward = taskReward;
    }
}
