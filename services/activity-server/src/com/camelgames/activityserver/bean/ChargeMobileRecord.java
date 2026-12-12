package com.camelgames.activityserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;

/**
 * 活动服务器上的数据表，
 * 给玩家手机发话费的记录
 */
@CacheAnnotation(prefix = "charge_m_c")
public class ChargeMobileRecord extends EntryObject implements SqlObject{   
    private static final long serialVersionUID = -3052107760478394036L;
    long id;
    long accountId;
    int activityId;
    int subtype;
    String mobile;
    long userId;
    int status = STATUS_INIT;
    long createTime;
    //上一次重试时间和重试的次数，这个是为有可能的重试预先准备的
    long lastRetryTime;
    int retryCount;
    int amount;
    
    public final static int STATUS_INIT = 0;
    public final static int STATUS_SEND_REQUEST = 1;
    public final static int STATUS_FINISHED = 2;
    
    transient Object[] oldColumnValue;

    public ChargeMobileRecord() {
        
    }
    
    public ChargeMobileRecord(long accountId, int activityId, int subType, String mobile, long userId, int amount) {
        this.accountId = accountId;
        this.activityId = activityId;
        this.subtype = subType;
        this.mobile = mobile;
        this.userId = userId;
        this.createTime = System.currentTimeMillis();
        this.lastRetryTime = 0;
        this.retryCount = 0;
        this.amount = amount;
    }
    
    public String getTransId() {
        return new Long(id).toString() + "_" + accountId + "_" + activityId + "_" + subtype;
    }
    
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
   
    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public int getActivityId() {
        return activityId;
    }

    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }

    public int getSubtype() {
        return subtype;
    }

    public void setSubtype(int subtype) {
        this.subtype = subtype;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.accountId = rs.getLong("account_id");
        this.activityId = rs.getInt("activity_id");
        this.subtype = rs.getInt("sub_type");
        this.mobile = rs.getString("mobile");
        this.userId = rs.getLong("user_id");
        this.status = rs.getInt("status");
        this.createTime = rs.getLong("create_time");
        this.lastRetryTime = rs.getLong("last_retry_time");
        this.retryCount = rs.getInt("retry_count");
        this.amount = rs.getInt("amount");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "account_id", "activity_id", "sub_type", "mobile","user_id", "status", 
                "create_time", "last_retry_time", "retry_count", "amount"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, accountId, activityId, subtype, mobile, userId, status, 
                createTime, lastRetryTime, retryCount, amount};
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
        return new String[] { "account_Id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public boolean isPersistent() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { accountId };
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
        return "charge_mobile_record";
    }
}
