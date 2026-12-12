package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_p_task_s")
public class UserPromoteTaskScore extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = -3423114018982700658L;
    long id;
    private long userId;
    private long activityId;
    UserPromoteActiveTaskType taskType;
    int score;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        taskType = IdEnum.get(UserPromoteActiveTaskType.class, rs.getInt("type"));
        score = rs.getInt("score");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "type", "score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, taskType.id(), score };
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
        return "user_promote_task_act_score";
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
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public long getEntryObjectId() {
        return id;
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

    public UserPromoteActiveTaskType getTaskType() {
        return taskType;
    }

    public void setTaskType(UserPromoteActiveTaskType taskType) {
        this.taskType = taskType;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public OwnerType getOwnerType() {
        // TODO Auto-generated method stub
        return OwnerType.User;
    }

}
