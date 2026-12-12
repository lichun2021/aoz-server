package com.camelgames.slg.gmtools.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;

public class UserBlacklist extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1404507802295280475L;
    long userId;
    long timestamp;
    String source;
    String currency;

    public long getUserId() {
        return userId;
    }

    public UserBlacklist setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public UserBlacklist setTimestamp(long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public String getSource() {
        return source;
    }

    public UserBlacklist setSource(String source) {
        this.source = source;
        return this;
    }

    public String getCurrency() {
        return currency;
    }

    public UserBlacklist setCurrency(String currency) {
        this.currency = currency;
        return this;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.timestamp = rs.getLong("timestamp");
        this.currency = rs.getString("currency");
        this.source = rs.getString("source");
    }

    public Map toMap() {
        HashMap map = new HashMap();
        map.put("user_id", userId);
        map.put("timestamp", timestamp);
        map.put("time", new Date(timestamp).toString());
        map.put("currency", currency);
        map.put("source", source);
        return map;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "timestamp", "currency", "source" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, timestamp, currency, source };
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    
    public boolean isPersistent() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return "user_blacklist";
    }

}
