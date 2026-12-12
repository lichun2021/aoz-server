package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "world_mission")
public class WorldMissionInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060526L;

    public final transient String EntryTableName = "world_mission";

    private transient Object[] oldColumnValue;

    private long id;
    private long currentNum;
    private long target1;
    private long target2;
    private long target3;
    private long target4;
    private long target5;
    private float rewardRatio;

    private int target1FinishTime;
    private int target2FinishTime;
    private int target3FinishTime;
    private int target4FinishTime;
    private int target5FinishTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.currentNum = rs.getLong("current_num");
        this.target1 = rs.getLong("target1");
        this.target2 = rs.getLong("target2");
        this.target3 = rs.getLong("target3");
        this.target4 = rs.getLong("target4");
        this.target5 = rs.getLong("target5");
        this.rewardRatio = rs.getFloat("reward_ratio");
        this.target1FinishTime = rs.getInt("target1_finishtime");
        this.target2FinishTime = rs.getInt("target2_finishtime");
        this.target3FinishTime = rs.getInt("target3_finishtime");
        this.target4FinishTime = rs.getInt("target4_finishtime");
        this.target5FinishTime = rs.getInt("target5_finishtime");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "current_num", "target1", "target2", "target3", "target4", "target5","reward_ratio", "target1_finishtime", "target2_finishtime",
                "target3_finishtime" ,"target4_finishtime","target5_finishtime"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.currentNum, this.target1, this.target2, this.target3, this.target4, this.target5, rewardRatio, target1FinishTime, target2FinishTime,
                target3FinishTime , target4FinishTime , target5FinishTime };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "current_num" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public int getGid() {
        return (int) id;
    }

    public long getCurrentNum() {
        return currentNum;
    }

    public long getTarget1() {
        return target1;
    }

    public long getTarget2() {
        return target2;
    }

    public long getTarget3() {
        return target3;
    }


    public void setId(long id) {
        this.id = id;
    }

    public void setGid(int gid) {
        this.id = gid;
    }

    public void setCurrentNum(long currentNum) {
        this.currentNum = currentNum;
    }

    public void setTarget1(long target1) {
        this.target1 = target1;
    }

    public void setTarget2(long target2) {
        this.target2 = target2;
    }

    public void setTarget3(long target3) {
        this.target3 = target3;
    }

    public void addCurrentNum(long addNum) {
        this.currentNum += addNum;
    }

    public float getRewardRatio() {
        return rewardRatio;
    }

    public void setRewardRatio(float rewardRatio) {
        this.rewardRatio = rewardRatio;
    }

    public int getTarget1FinishTime() {
        return target1FinishTime;
    }

    public void setTarget1FinishTime(int target1FinishTime) {
        this.target1FinishTime = target1FinishTime;
    }

    public int getTarget2FinishTime() {
        return target2FinishTime;
    }

    public void setTarget2FinishTime(int target2FinishTime) {
        this.target2FinishTime = target2FinishTime;
    }

    public int getTarget3FinishTime() {
        return target3FinishTime;
    }

    public void setTarget3FinishTime(int target3FinishTime) {
        this.target3FinishTime = target3FinishTime;
    }
    
    public long getTarget4() {
        return target4;
    }

    public void setTarget4(long target4) {
        this.target4 = target4;
    }

    public long getTarget5() {
        return target5;
    }

    public void setTarget5(long target5) {
        this.target5 = target5;
    }

    public int getTarget4FinishTime() {
        return target4FinishTime;
    }

    public void setTarget4FinishTime(int target4FinishTime) {
        this.target4FinishTime = target4FinishTime;
    }

    public int getTarget5FinishTime() {
        return target5FinishTime;
    }

    public void setTarget5FinishTime(int target5FinishTime) {
        this.target5FinishTime = target5FinishTime;
    }

    public void resetProgress(int currentNum) {
        this.currentNum = currentNum;
        if (this.currentNum < this.target1) {
            this.target1FinishTime = 0;
        }
        if (this.currentNum < this.target2) {
            this.target2FinishTime = 0;
        }
        if (this.currentNum < this.target3) {
            this.target3FinishTime = 0;
        }
        if (this.currentNum < this.target4) {
            this.target4FinishTime = 0;
        }
        if (this.currentNum < this.target5) {
            this.target5FinishTime = 0;
        }
    }

    public boolean isFinished() {
        return this.target5FinishTime > 0;
    }

}
