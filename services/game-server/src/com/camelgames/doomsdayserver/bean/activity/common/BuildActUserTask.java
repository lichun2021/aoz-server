package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "build_act_user_task_")
public class BuildActUserTask extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "build_act_user_task";

    private long id;
    private long actId;
    private long userId;
    private Map<Integer, Integer> pageReward = Maps.newHashMap();
    private Map<Integer, Integer> tasks = Maps.newHashMap();
    private Map<Integer, Integer> taskReward = Maps.newHashMap();
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.userId = rs.getLong("user_id");
        this.pageReward = GameUtility.convertListStringToMap(rs.getString("page_reward"));
        this.tasks = GameUtility.convertListStringToMap(rs.getString("tasks"));
        this.taskReward = GameUtility.convertListStringToMap(rs.getString("task_reward"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "user_id", "page_reward", "tasks", "task_reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, actId, userId, GameUtility.convertIntMapToStr(pageReward), GameUtility.convertIntMapToStr(tasks), GameUtility.convertIntMapToStr(taskReward) };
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getPageReward() {
        return pageReward;
    }

    public void setPageReward(Map<Integer, Integer> pageReward) {
        this.pageReward = pageReward;
    }

    public Map<Integer, Integer> getTasks() {
        return tasks;
    }

    public void setTasks(Map<Integer, Integer> tasks) {
        this.tasks = tasks;
    }

    public Map<Integer, Integer> getTaskReward() {
        return taskReward;
    }

    public void setTaskReward(Map<Integer, Integer> taskReward) {
        this.taskReward = taskReward;
    }
}
