package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RandomTaskStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
@CacheAnnotation(prefix = "u_random_task")
public class UserRandomTask extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 8572993902072114104L;

    public static final String EntryTableName = "user_random_task";

    long id;
    long userId;
    int taskId;
    int finishedValue;
    int targetValue;
    RandomTaskStatus status;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.taskId = rs.getInt("task_id");
        this.finishedValue = rs.getInt("finished_value");
        this.targetValue = rs.getInt("target_value");
        this.status = IdEnum.get(RandomTaskStatus.class, rs.getInt("status"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "task_id", "finished_value", "target_value", "status"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, taskId, finishedValue,targetValue, status.id()};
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
        return new String[]{"finished_value"};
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }  

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getFinishedValue() {
        return finishedValue;
    }

    public void setFinishedValue(int finishedValue) {
        this.finishedValue = finishedValue;
    }

    public int getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(int targetValue) {
        this.targetValue = targetValue;
    }

    public RandomTaskStatus getStatus() {
        return status;
    }

    public void setStatus(RandomTaskStatus status) {
        this.status = status;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public boolean isFinished(){
        return this.status == RandomTaskStatus.finished || this.status == RandomTaskStatus.reward;
    }
    public boolean isReward(){
        return this.status == RandomTaskStatus.reward;
    }
    
    public boolean isUnfinished(){
        return this.status == RandomTaskStatus.unfinished;
    }

}