package com.camelgames.doomsdayserver.bean.activity.common;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alliance_bounty_prob")
public class AllianceBountyProbDecay extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1210943320439175324L;
    public static final String EntryTableName = "alliance_bounty_prob_decay";
    private transient Object[] oldColumnValue;

   /*
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL DEFAULT '0',
  `activity_id` bigint NOT NULL DEFAULT '0' COMMENT '活动id',
  `task_type` varchar(100) NOT NULL DEFAULT '0' COMMENT '活动类型',
  `request_count` int NOT NULL DEFAULT '0' COMMENT '该请求的次数',
  */
    private long id;
    private long userId;
    private long activityId;
    private int decayType;
    private String taskType = "";
    private String taskId = "";
    private int requestCount = 0;
    private int whenRefresh = -1;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        decayType = rs.getInt("decay_type");
        taskType = rs.getString("task_type");
        taskId = rs.getString("task_id");
        requestCount = rs.getInt("request_count");
        whenRefresh = rs.getInt("when_refresh");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "decay_type", "task_type", "task_id", "request_count", "when_refresh" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, decayType, taskType, taskId, requestCount, whenRefresh };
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
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long uid) {
        this.userId = uid;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long aid) {
        this.activityId = aid;
    }
    
    public int getDecayType() {
        return decayType;
    }
    
    public void setDecayType(int t) {
        decayType = t;
    }
    
    public String getTaskType() {
        return taskType;
    }
    
    public void setTaskType(String ty) {
        this.taskType = ty;
    }
    
    public String getTaskId() {
        return taskId;
    }
    
    public void setTaskId(String t) {
        taskId = t;
    }
    
    public int getRequestCount() {
        return requestCount;
    }
    
    public void setRequestCount(int c) {
        this.requestCount = c;
    }
    
    public int getWhenRefresh() {
        return whenRefresh;
    }
    
    public void setWhenRefresh(int r) {
        whenRefresh = r;
    }
}
