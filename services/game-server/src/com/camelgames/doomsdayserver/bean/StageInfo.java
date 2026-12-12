package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "stage_info")
public class StageInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -5871209234585166643L;
    long id;
    int stageLevel;
    int startTime; //阶段开始时间
    int beginFinishTime; //阶段可以结束时间限制，如果为0表示这个阶段不能结束
    int forceFinishTime; //阶段强制结束时间限制
    int actualFinishTime;//阶段实际结束时间
    boolean finished;
    
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        stageLevel = rs.getInt("stage_level");
        startTime = rs.getInt("start_time");
        beginFinishTime = rs.getInt("begin_finish_time");
        forceFinishTime = rs.getInt("force_finish_time");
        actualFinishTime = rs.getInt("actual_finish_time");
        finished = rs.getBoolean("finished");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "stage_level", "start_time", "begin_finish_time", "force_finish_time", "actual_finish_time", "finished" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, stageLevel, startTime, beginFinishTime, forceFinishTime, actualFinishTime, finished };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    public long getId() {
        return id;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return "world_stage";
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public int getStageLevel() {
        return stageLevel;
    }

    public void setStageLevel(int stage) {
        this.stageLevel = stage;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getBeginFinishTime() {
        return beginFinishTime;
    }

    public void setBeginFinishTime(int beginFinishTime) {
        this.beginFinishTime = beginFinishTime;
    }

    public int getForceFinishTime() {
        return forceFinishTime;
    }

    public void setForceFinishTime(int forceFinishTime) {
        this.forceFinishTime = forceFinishTime;
    }

    public int getActualFinishTime() {
        return actualFinishTime;
    }

    public void setActualFinishTime(int actualFinishTime) {
        this.actualFinishTime = actualFinishTime;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}