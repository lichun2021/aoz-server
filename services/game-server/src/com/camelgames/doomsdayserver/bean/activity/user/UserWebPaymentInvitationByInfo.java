package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_web_payment_invitation_by_info")
public class UserWebPaymentInvitationByInfo extends EntryObject implements SqlObject {

    public static final String EntryTableName = "user_web_payment_invitation_by_info";

    private long userId;
    private String inviteByUserCode;
    private long inviteByUserId;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.inviteByUserCode = rs.getString("invite_by_user_code");
        this.inviteByUserId = rs.getLong("invite_by_user_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "invite_by_user_code", "invite_by_user_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.inviteByUserCode, this.inviteByUserId };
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


    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setInviteByUserId(long inviteByUserId) {
        this.inviteByUserId = inviteByUserId;
    }

    public long getUserId() {
        return userId;
    }

    public long getInviteByUserId() {
        return inviteByUserId;
    }

    public String getInviteByUserCode() {
        return inviteByUserCode;
    }

    public void setInviteByUserCode(String inviteByUserCode) {
        this.inviteByUserCode = inviteByUserCode;
    }
}
