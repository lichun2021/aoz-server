package com.camelgames.activityserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;


@CacheAnnotation(prefix = "crossact_s")
public class CrossRemoteCycleActState extends EntryObject implements SqlObject {

    /**
     * 
     */
    public static  final int init_status = 0;
    public static final int group_status = 1;
    
    private static final long serialVersionUID = 7875585960185312130L;
    public static final transient String EntryTableName = "cross_cycle_act_state";
    private long id;
    private long activityId;
    private int baseTime;
    private int startTime;
    private int num;
    private int cycleType;
    private int status;// 0初始，已分组
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.startTime = rs.getInt("start_time");
        this.status = rs.getInt("status");
        this.num = rs.getInt("num");
        cycleType = rs.getInt("cycle_type");
        this.baseTime = rs.getInt("base_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "base_time","start_time", "num", "cycle_type", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, activityId, baseTime, startTime, num, cycleType, status };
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

    public long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public boolean isStarted() {
        return System.currentTimeMillis()/1000 >= this.startTime;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public int getCycleType() {
        return cycleType;
    }

    public void setCycleType(int cycleType) {
        this.cycleType = cycleType;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getBaseTime() {
        return baseTime;
    }

    public void setBaseTime(int baseTime) {
        this.baseTime = baseTime;
    }

  
    @Override
    public boolean isPersistent() {
        // TODO Auto-generated method stub
        return false;
    }
}
