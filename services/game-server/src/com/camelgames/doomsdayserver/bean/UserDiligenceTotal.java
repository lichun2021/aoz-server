package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "user_di_t")
public class UserDiligenceTotal extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365214293629896471L;

    public static final String EntryTableName = "user_diligence_total";
    
    private long userId;
    private int value;
    private List<Integer> stepStatus = Lists.newArrayList();//z币领取状态 0 不可领取 1 可领取 2 已领取

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.value = rs.getInt("value");
        this.stepStatus = GameUtility.convertStringToList(rs.getString("step_status"),Integer.class);
        
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"user_id",  "value", "step_status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {this.userId,this.value, GameUtility.convertListToString(this.stepStatus)};
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
        return EntryTableName;
    }
    


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    
    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
    
    public List<Integer> getStepStatus() {
        return stepStatus;
    }

    public void setStepStatus(List<Integer> stepStatus) {
        this.stepStatus = stepStatus;
    }
    
    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

}
