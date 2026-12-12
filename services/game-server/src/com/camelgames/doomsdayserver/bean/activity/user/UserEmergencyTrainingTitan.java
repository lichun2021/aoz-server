package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "u_e_t_titan")
public class UserEmergencyTrainingTitan extends EntryObject implements SqlObject {
    private static final long serialVersionUID = - 7120254335691776996L;
    private long id;
    private long userId;
    private long activityId;
    private int titanType;
    private int configGid;

    transient Object[] oldColumnValue;
    public static final String EntryTableName = "user_et_titan";

    public UserEmergencyTrainingTitan() {
    }

    public UserEmergencyTrainingTitan(long userId, long activityId, int titanType) {
        this.userId = userId;
        this.activityId = activityId;
        this.titanType = titanType;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        titanType = rs.getInt("titan_type");
        configGid = rs.getInt("config_gid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "titan_type", "config_gid" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, titanType, configGid };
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
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getTitanType() {
        return titanType;
    }

    public void setTitanType(int titanType) {
        this.titanType = titanType;
    }

    public int getConfigGid() {
        return configGid;
    }

    public void setConfigGid(int configGid) {
        this.configGid = configGid;
    }
}
