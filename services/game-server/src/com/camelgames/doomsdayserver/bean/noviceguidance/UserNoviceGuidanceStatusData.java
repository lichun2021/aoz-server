package com.camelgames.doomsdayserver.bean.noviceguidance;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @Title: UserNoviceGuidanceStatusData
 * @ClassName: com.camelgames.doomsdayserver.bean.noviceguidance.UserNoviceGuidanceStatusData.java
 * @Description: 用户引导数据情况
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-11-16
 */
@CacheAnnotation(prefix = "user_novice_guidance_", merge = true, transfer = true)
public class UserNoviceGuidanceStatusData extends EntryObject implements SqlObject {

    public static final String EntryTableName = "user_novice_guidance_status_data";
    private static final long serialVersionUID = -3905921575524475394L;

    long id;
    long userId;
    int actType;
    long activityId;
    int status;//0,未完成;1,已完成
    int updateTimeInt;//更新时间

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        actType = rs.getInt("act_type");
        activityId = rs.getLong("activity_id");
        status = rs.getInt("status");
        updateTimeInt = rs.getInt("update_time_int");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "act_type", "activity_id", "status", "update_time_int"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, userId, actType, activityId, status, updateTimeInt};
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
        return new String[]{"user_id"};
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
        return new long[]{userId};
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

    public int getActType() {
        return actType;
    }

    public void setActType(int actType) {
        this.actType = actType;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getUpdateTimeInt() {
        return updateTimeInt;
    }

    public void setUpdateTimeInt(int updateTimeInt) {
        this.updateTimeInt = updateTimeInt;
    }
}