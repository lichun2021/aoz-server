package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "op_et_t_log")
public class OperateEtTaskLog extends OperateLog {
    private static final long serialVersionUID = 1L;
    public static final String EntryTableName = "operate_et_task_log";

    private long activityId;
    private String type;
    private int taskId;
    private int star;
    private int accept;
    private int complete;
    private int expire;
    private int giveUp;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.type = rs.getString("type");
        this.taskId = rs.getInt("task_id");
        this.star = rs.getInt("star");
        this.accept = rs.getInt("accept");
        this.complete = rs.getInt("complete");
        this.expire = rs.getInt("expire");
        this.giveUp = rs.getInt("giveup");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "uid", "date_id", "last_time", "city_level",
                "activity_id", "type", "task_id", "star", "accept", "complete", "expire", "giveup"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, userId, uid, dateId, lastTime, cityLevel,
                activityId, type, taskId, star, accept, complete, expire, giveUp
        };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getStar() {
        return star;
    }

    public void setStar(int star) {
        this.star = star;
    }

    public int getAccept() {
        return accept;
    }

    public void setAccept(int accept) {
        this.accept = accept;
    }

    public int getComplete() {
        return complete;
    }

    public void setComplete(int complete) {
        this.complete = complete;
    }

    public int getExpire() {
        return expire;
    }

    public void setExpire(int expire) {
        this.expire = expire;
    }

    public int getGiveUp() {
        return giveUp;
    }

    public void setGiveUp(int giveUp) {
        this.giveUp = giveUp;
    }
}
