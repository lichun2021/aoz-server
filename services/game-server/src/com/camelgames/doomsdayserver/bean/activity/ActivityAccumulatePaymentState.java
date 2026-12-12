package com.camelgames.doomsdayserver.bean.activity;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "act_accumulate_payment_state")
public class ActivityAccumulatePaymentState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3241557392531025889L;
    private static final transient String EntryTableName = "activity_accumulate_payment_state";
    private long activityId;
    private int startSendMailTime;
    private int finishSendMailTime;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.startSendMailTime = rs.getInt("start_send_mail_time");
        this.finishSendMailTime = rs.getInt("finish_send_mail_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "start_send_mail_time", "finish_send_mail_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, startSendMailTime, finishSendMailTime };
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

    public int getStartSendMailTime() {
        return startSendMailTime;
    }

    public void setStartSendMailTime(int startSendMailTime) {
        this.startSendMailTime = startSendMailTime;
    }

    public int getFinishSendMailTime() {
        return finishSendMailTime;
    }

    public void setFinishSendMailTime(int finishSendMailTime) {
        this.finishSendMailTime = finishSendMailTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
