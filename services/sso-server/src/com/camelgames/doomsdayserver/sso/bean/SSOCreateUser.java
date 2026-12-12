package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * A通过RPCSSOCreateNewUser创建B, B通过RPCSSOCreateNewUser创建C, C通过RPCSSOCreateNewUser创建D
 * 
 * B的ssoUserId=A, ssoUserId2=A 
 * 
 * C的ssoUserId=A, ssoUserId2=B 
 * 
 * D的ssoUserId=A, ssoUserId2=C
 *
 */
public class SSOCreateUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1l;

    long userId;
    int ssoServerId;
    long ssoUserId;
    long ssoUserId2;

    int isPhoneBind;
    int lastupdatetime;
    int isascribed;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        ssoServerId = rs.getInt("sso_server_id");
        ssoUserId = rs.getLong("sso_user_id");
        ssoUserId2 = rs.getLong("sso_user_id2");
        isPhoneBind = rs.getInt("isPhoneBind");
        lastupdatetime = rs.getInt("lastupdatetime");
        isascribed = rs.getInt("isascribed");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "sso_server_id", "sso_user_id", "sso_user_id2", "isPhoneBind", "lastupdatetime", "isascribed" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.ssoServerId, this.ssoUserId, this.ssoUserId2, this.isPhoneBind, this.lastupdatetime, this.isascribed };
    }

    @Override
    public Object[] getOldColumnValue() {
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
    }

    @Override
    public String[] getSqlOwnerFields() {
        return null;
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
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return "sso_create_user";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getUserId() {
        return userId;
    }

    public int getSsoServerId() {
        return ssoServerId;
    }

    public long getSsoUserId() {
        return ssoUserId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setSsoServerId(int ssoServerId) {
        this.ssoServerId = ssoServerId;
    }

    public void setSsoUserId(long ssoUserId) {
        this.ssoUserId = ssoUserId;
    }

    public long getSsoUserId2() {
        return ssoUserId2;
    }

    public void setSsoUserId2(long ssoUserId2) {
        this.ssoUserId2 = ssoUserId2;
    }

    public int getIsPhoneBind() {
        return isPhoneBind;
    }

    public int getLastupdatetime() {
        return lastupdatetime;
    }

    public int getIsascribed() {
        return isascribed;
    }

    public void setIsPhoneBind(int isPhoneBind) {
        this.isPhoneBind = isPhoneBind;
    }

    public void setLastupdatetime(int lastupdatetime) {
        this.lastupdatetime = lastupdatetime;
    }

    public void setIsascribed(int isascribed) {
        this.isascribed = isascribed;
    }

}