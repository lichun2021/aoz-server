package com.camelgames.doomsdayserver.bean.activity;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "act_slaughter_c")
public class ActivitySlaughterCarnivalState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3324088891978382742L;
    private static final transient String EntryTableName = "activity_slaughter_carnival_state";
    private long activityId;
    private int startTime;
    private int finishTime;
    private boolean sendRankMail;
    private int sendRankTime;
    private boolean returnWoundSoldier;
    private int returnWoundTime;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.startTime = rs.getInt("start_time");
        this.finishTime = rs.getInt("finish_time");
        this.sendRankMail = rs.getBoolean("send_rank_mail");
        this.sendRankTime = rs.getInt("send_rank_time");
        this.returnWoundSoldier = rs.getBoolean("return_wound_soldier");
        this.returnWoundTime = rs.getInt("return_wound_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "start_time", "finish_time", "send_rank_mail", "send_rank_time", "return_wound_soldier", "return_wound_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, startTime, finishTime, sendRankMail, sendRankTime, returnWoundSoldier, returnWoundTime };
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.activityId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.activityId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.activityId;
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

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public boolean isSendRankMail() {
        return sendRankMail;
    }

    public void setSendRankMail(boolean sendRankMail) {
        this.sendRankMail = sendRankMail;
    }

    public int getSendRankTime() {
        return sendRankTime;
    }

    public void setSendRankTime(int sendRankTime) {
        this.sendRankTime = sendRankTime;
    }

    public boolean isReturnWoundSoldier() {
        return returnWoundSoldier;
    }

    public void setReturnWoundSoldier(boolean returnWoundSoldier) {
        this.returnWoundSoldier = returnWoundSoldier;
    }

    public int getReturnWoundTime() {
        return returnWoundTime;
    }

    public void setReturnWoundTime(int returnWoundTime) {
        this.returnWoundTime = returnWoundTime;
    }

}
