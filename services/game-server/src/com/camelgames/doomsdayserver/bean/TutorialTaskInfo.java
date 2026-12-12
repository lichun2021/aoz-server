package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "tu_task_in")
public class TutorialTaskInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3561989131653879278L;

    private long userId;

    // key taskId,value count
    private Map<Integer, Integer> tasks = Maps.newHashMap();
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        tasks = GameUtility.parseTypeCountStringToMap(rs.getString("tasks"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "tasks" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.parseTypeCountMapToString(this.tasks) };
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
        return "tutorial_task_info";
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getTasks() {
        return tasks;
    }

    public void setTasks(Map<Integer, Integer> tasks) {
        this.tasks = tasks;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}