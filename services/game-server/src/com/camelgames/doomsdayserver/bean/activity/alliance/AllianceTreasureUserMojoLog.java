package com.camelgames.doomsdayserver.bean.activity.alliance;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alliance_treasure_user_mojo_log")
public class AllianceTreasureUserMojoLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 2210943320439175326L;
    public static final String EntryTableName = "alliance_treasure_user_mojo_log";
    private transient Object[] oldColumnValue;
    
    private long id;
    private long userId;
    private long activityId;
    private long allianceId;
    private long mojo;
    private long paymentId;
    private long paymentTime;
    private String orderId;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.allianceId = rs.getLong("alliance_id");
        this.mojo = rs.getLong("mojo");
        this.paymentId = rs.getLong("payment_id");
        this.paymentTime = rs.getLong("payment_time");
        this.orderId = rs.getString("order_id");
    }
    
    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "user_id", "activity_id", "alliance_id", "mojo", "payment_id", "payment_time", "order_id"};
    }
    
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, userId, activityId, allianceId, mojo, paymentId, paymentTime, orderId};
    }
    
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public boolean isArrayElement() {
        // TODO Auto-generated method stub
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }
    
    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
    
    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }
    
    public long getAllianceId() {
        return allianceId;
    }
    
    public void setMojo(long mojo) {
        this.mojo = mojo;
    }
    
    public long getMojo() {
        return mojo;
    }
    
    public void setPaymentId(long paymentId) {
        this.paymentId = paymentId;
    }
    
    public long getPaymentId() {
        return paymentId;
    }
    
    public void setPaymentTime(long time) {
        this.paymentTime = time;
    }
    
    public long getPaymentTime() {
        return paymentTime;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
