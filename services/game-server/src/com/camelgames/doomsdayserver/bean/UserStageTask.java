package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "user_stage_task_")
public class UserStageTask extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "user_stage_task";

    private long id;
    private long userId;
    private int taskId;
    private int groupId;
    private long currentValue;
    private long targetValue;
    private boolean guide;
    private boolean taskRewards;
    private boolean groupRewards;
    private int confVersion;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.taskId = rs.getInt("task_id");
        this.groupId = rs.getInt("group_id");
        this.currentValue = rs.getLong("cur_val");
        this.targetValue = rs.getLong("tar_val");
        this.guide = rs.getBoolean("guide");
        this.taskRewards = rs.getBoolean("task_r");
        this.groupRewards = rs.getBoolean("group_r");
        this.confVersion = rs.getInt("conf_version");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "task_id", "group_id", "cur_val", "tar_val", "guide", "task_r", "group_r" , "conf_version"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.taskId, this.groupId, this.currentValue, this.targetValue, this.guide, this.taskRewards, this.groupRewards, this.confVersion };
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
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "target" };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public int getTaskId() {
        return taskId;
    }

    public boolean isGuide() {
        return guide;
    }

    public boolean isTaskRewards() {
        return taskRewards;
    }

    public boolean isGroupRewards() {
        return groupRewards;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public void setGuide(boolean guide) {
        this.guide = guide;
    }

    public void setTaskRewards(boolean taskRewards) {
        this.taskRewards = taskRewards;
    }

    public void setGroupRewards(boolean groupRewards) {
        this.groupRewards = groupRewards;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public long getCurrentValue() {
        return currentValue;
    }

    public long getTargetValue() {
        return targetValue;
    }

    public void setCurrentValue(long currentValue) {
        this.currentValue = currentValue;
    }

    public void setTargetValue(long targetValue) {
        this.targetValue = targetValue;
    }
    
    public int getConfVersion() {
        return confVersion;
    }

    public void setConfVersion(int confVersion) {
        this.confVersion = confVersion;
    }

    public boolean isComplete() {
        return this.currentValue >= this.targetValue || this.taskRewards;
    }

}
