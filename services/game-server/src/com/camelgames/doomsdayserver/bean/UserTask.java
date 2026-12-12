package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 玩家任务表,
 * 
 * 特别注意:所有与等级有关的任务,记录数值时要加1, 因为等级默认从0开始╮(╯▽╰)╭
 */
@CacheAnnotation(prefix = "user_task")
public class UserTask extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -1365494393629896471L;

    private long id;

    private long userId;

    /**
     * 任务线ID
     */
    private int line;

    /**
     * 任务要求数值记录
     */
    private int target;

    private int curTask; // 这个字段可以废弃了,每次会计算每条线上的当前任务

    /**
     * 任务状态Map<任务ID, 任务状态>
     */
    private HashMap<Integer, Integer> tasks = new HashMap<Integer, Integer>();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.line = rs.getInt("line");
        this.target = rs.getInt("target");
        this.curTask = rs.getInt("cur_task");
        this.tasks = GameUtility.parseTypeCountStringToMap(rs.getString("tasks"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "line", "target", "cur_task", "tasks" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, line, target, curTask, GameUtility.parseTypeCountMapToString(tasks) };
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return "user_task";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line = line;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    public int getCurTask() {
        return curTask;
    }

    public void setCurTask(int curTask) {
        this.curTask = curTask;
    }

    public HashMap<Integer, Integer> getTasks() {
        return tasks;
    }

    public void setTasks(HashMap<Integer, Integer> tasks) {
        this.tasks = tasks;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
