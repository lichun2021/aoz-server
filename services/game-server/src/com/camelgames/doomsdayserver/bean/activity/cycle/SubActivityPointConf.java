package com.camelgames.doomsdayserver.bean.activity.cycle;

import com.camelgames.doomsdayserver.GameEnums.CycleGroupActivityTaskType;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;

public class SubActivityPointConf {
    private int taskId;
    private CycleGroupActivityTaskType actType;
    private int count;
    private int gid;
    private int level;
    private int score;
    public SubActivityPointConf(CycleGroupActivityTaskType actType){
        this.actType = actType;
    }
    public SubActivityPointConf(CycleGroupActivityTaskType actType, Row row) {
           taskId = row.getCellByName("task_id").getInt();
           this.actType = actType;
        if (actType == CycleGroupActivityTaskType.CollectResource) {            
            count = row.getCellByName("count").getInt();
            gid = row.getCellByName("gid").getInt();
            gid = (gid == GlobalType.mojo.getId() ? GlobalType.freeMojo.getId() : gid);
            score = row.getCellByName("score").getInt();

        } else {
            count = row.getCellByName("count").getInt();
            level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            score = row.getCellByName("score").getInt();
        }
    }
    
    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public CycleGroupActivityTaskType getActType() {
        return actType;
    }

    public void setActType(CycleGroupActivityTaskType actType) {
        this.actType = actType;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public final ActivityScorePoint toMessage() {
        ActivityScorePoint message = new ActivityScorePoint();
        if (actType == CycleGroupActivityTaskType.CollectResource) {
            message.gid = this.gid;
            message.level = 0L;
            message.count = this.count;
            message.score = this.score;
            
        } else {
            message.gid = 0;
            message.level = this.level + 1;
            message.count = this.count;
            message.score = this.score;
        }
      
        return message;
    }
}
