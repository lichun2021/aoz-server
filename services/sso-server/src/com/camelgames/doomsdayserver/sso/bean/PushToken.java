package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

public class PushToken  extends EntryObject implements SqlObject {
    
     /**
     * 
     */
    private static final long serialVersionUID = -6868383434034749553L;
    long userId;
     String apnToken;
     String gcmToken;
     
     @Override
     public void processRow(ResultSet rs) throws SQLException {
         userId = rs.getLong("user_id");
         apnToken = rs.getString("apn_token");
         gcmToken = rs.getString("gcm_token");
     }

     @Override
     public String getEntryObjectIdColunm() {
         return "user_id";
     }

     @Override
     public String[] getEntryColunms() {
         return new String[] { "user_id", "apn_token", "gcm_token"};
     }

     @Override
     public Object[] getEntryColunmValues() {
         return new Object[] { userId, apnToken, gcmToken};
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
         return new String[]{"user_id"};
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
     public void setEntryObjectId(long id) {
         this.userId = id;
     }

     @Override
     public long getEntryObjectId() {
         return userId;
     }

     @Override
     public String getEntryTableName() {
         return "push_token";
     }


     public long getUserId() {
         return userId;
     }

     public void setUserId(long userId) {
         this.userId = userId;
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

    @Override
     public OwnerType getOwnerType() {
         // TODO Auto-generated method stub
         return OwnerType.User;
     }

     

 }
