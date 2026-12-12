package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "ubg")
public class UserBindGiftcard extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1019363755327872902L;
    private static final String EntryTableName = "user_bind_giftcard";
    
    long userId;
    String deviceId;
    float cash;
    float balance;
    int activeTime;
    long groupId;
    float cumulativeConsume;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        deviceId = rs.getString("device_id");
        cash = rs.getFloat("cash");
        balance = rs.getFloat("balance");
        activeTime = rs.getInt("active_time");
        groupId = rs.getLong("group_id");
        cumulativeConsume = rs.getFloat("cumulative_consume");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "device_id", "cash", "balance", "active_time", "group_id", "cumulative_consume" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, deviceId, cash, balance, activeTime, groupId, cumulativeConsume };
    }

    transient private Object[] oldColumnValue = null;
    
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

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public float getCash() {
        return cash;
    }
    
    public void setCash(float cash) {
        this.cash = cash;
    }
    
    public float getBalance() {
        return balance;
    }
    
    public void setBalance(float balance) {
        this.balance = balance;
    }
    
    public void pay(float price) {
        this.balance = Math.max(0, this.balance - price);
        this.cumulativeConsume += price;
    }
    
    public int getActiveTime() {
        return activeTime;
    }
    
    public void setActiveTime(int activeTime) {
        this.activeTime = activeTime;
    }
    
    public long getGroupId() {
        return groupId;
    }
    
    public void setGroupId(long groupId) {
        this.groupId = groupId;
    }
    
    public float getCumulativeConsume() {
        return cumulativeConsume;
    }
    
    public void setCumulativeConsume(float cumulativeConsume) {
        this.cumulativeConsume = cumulativeConsume;
    }
}
