package com.camelgames.doomsdayserver.bean.activity;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "activity_surprise_box_state")
public class ActivitySurpriseBoxState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -2467237506095265561L;
    private static final transient String EntryTableName = "activity_surprise_box_state";
    private long activityId;
    private int startTime;
    private int endTime;
    private boolean sendMail;
    private int sendMailTime;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.startTime = rs.getInt("start_time");
        this.endTime = rs.getInt("end_time");
        this.sendMail = rs.getBoolean("send_mail");
        this.sendMailTime = rs.getInt("send_mail_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "start_time", "end_time", "send_mail", "send_mail_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, startTime, endTime, sendMail, sendMailTime };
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

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public boolean isSendMail() {
        return sendMail;
    }

    public void setSendMail(boolean sendMail) {
        this.sendMail = sendMail;
    }

    public int getSendMailTime() {
        return sendMailTime;
    }

    public void setSendMailTime(int sendMailTime) {
        this.sendMailTime = sendMailTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
