package com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "user_accl_task")
public class UserAcClTaskAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6531362161485747895L;
    private static final transient String EntryTableName = "user_accl_task_act";
    private long id;

    private long userId;
    private long actId;
    /**
     * 任务状态List<任务ID, 任务状态,任务进度>
     */
    private List<Integer> tasks = Lists.newArrayList();
    private int lastLoginDay;

    //当前完成任务所处的阶段
    private int curStage;

    //上次打开面板的所处的阶段
    private int lastStage;

    private int start;
    private int end;


    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.actId = rs.getLong("act_id");
        this.lastLoginDay = rs.getInt("last_login_day");
        this.tasks = GameUtility.convertStringToList(rs.getString("tasks"), Integer.class);
        this.curStage = rs.getInt("cur_stage");
        this.lastStage = rs.getInt("last_stage");
        this.start = rs.getInt("start");
        this.end = rs.getInt("end");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "act_id", "tasks", "last_login_day", "cur_stage", "last_stage","start", "end"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, userId, actId, GameUtility.convertListToString(tasks), this.lastLoginDay, this.curStage, this.lastStage, this.start, this.end};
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
        return new String[]{"user_id"};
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
        return new long[]{this.userId};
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
        return EntryTableName;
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

    public List<Integer> getTasks() {
        return tasks;
    }

    public void setTasks(List<Integer> tasks) {
        this.tasks = tasks;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getLastLoginDay() {
        return lastLoginDay;
    }

    public void setLastLoginDay(int lastLoginDay) {
        this.lastLoginDay = lastLoginDay;
    }

    public int getCurStage() {
        return curStage;
    }

    public void setCurStage(int curStage) {
        this.curStage = curStage;
    }

    public int getLastStage() {
        return lastStage;
    }

    public void setLastStage(int lastStage) {
        this.lastStage = lastStage;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
