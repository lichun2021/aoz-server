package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "iapn")
public class PushToken extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 1490158258447134269L;

    public static final String EntryTableName = "ios_apn";

    long id;
    String apnToken;
    String gcmToken;
    String geTuiToken;
    transient Object[] oldValues;
    String huaweiToken;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        apnToken = rs.getString("apn_token");
        gcmToken = rs.getString("gcm_token");
        geTuiToken = rs.getString("ge_tui_token");
        huaweiToken = rs.getString("huawei_token");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "apn_token", "gcm_token", "ge_tui_token", "huawei_token"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, apnToken, gcmToken, geTuiToken, huaweiToken};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        oldValues = oldColumnValue;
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

    public String getApnToken() {
        return apnToken;
    }

    public void setApnToken(String apnToken) {
        this.apnToken = apnToken;
    }

    public String getGcmToken() {
        return gcmToken;
    }

    public void setGcmToken(String gcmToken) {
        this.gcmToken = gcmToken;
    }

    public String getHuaweiToken() {
        return huaweiToken;
    }

    public void setHuaweiToken(String huaweiToken) {
        this.huaweiToken = huaweiToken;
    }

    public String getGeTuiToken() {
        return geTuiToken;
    }

    public void setGeTuiToken(String geTuiToken) {
        this.geTuiToken = geTuiToken;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
