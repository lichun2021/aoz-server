package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * gs库的用户打点信息.
 *
 */
@CacheAnnotation(prefix = "u_t_stat")
public class UserTutorStat extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -6056701740840540127L;

    public static final String EntryTableName = "user_tutor_stat";

    private long id;
    private long userId;
    private String groupValueStr;
    private String step;
    private long createTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.groupValueStr = rs.getString("group_value_str");
        this.step = rs.getString("step");
        this.createTime = rs.getLong("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id",  "group_value_str", "step", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId,  this.groupValueStr, this.step, this.createTime };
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
        return this.id;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public String getGroupValueStr() {
        return groupValueStr;
    }

    public long getCreateTime() {
        return createTime;
    }
    
    public String getStep(){
    	return step;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setStep(String step) {
        this.step = step;
    }


    public void setGroupValueStr(String groupValueStr) {
        this.groupValueStr = groupValueStr;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    @Override
    public OwnerType getOwnerType() {
        // TODO Auto-generated method stub
        return OwnerType.User;
    }

}