package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_web_payment_invitation_record")
public class UserWebPaymentInvitationRecord extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 737246822078505032L;
    public static final String EntryTableName = "user_web_payment_invitation_record";

    private long userId;
    private long activityId;
    private long inviteByUserId;
    private boolean processed;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.inviteByUserId = rs.getLong("invite_by_user_id");
        this.processed = rs.getBoolean("processed");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "activity_id", "invite_by_user_id", "processed" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.activityId, this.inviteByUserId, this.processed };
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
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setInviteByUserId(long inviteByUserId) {
        this.inviteByUserId = inviteByUserId;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
    }

    public long getActivityId() {
        return activityId;
    }

    public long getUserId() {
        return userId;
    }

    public long getInviteByUserId() {
        return inviteByUserId;
    }

    public boolean isProcessed() {
        return processed;
    }
}
