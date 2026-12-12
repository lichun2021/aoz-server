package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;

public class UserPromoteTaskActivityConf {
    protected ActivityBaseConf base;

    private List<RewardConf> rewardConfs;
    private List<SubActiveTask> taskList;
    private Map<UserPromoteActiveTaskType, SubActiveTask> taskMap;

    public boolean timeIsInActivity(int time) {
        if (base.getBeginTime() <= time && time <= base.getEndTime()) {
            return true;
        }
        return false;
    }

    public boolean isFinished() {
        return Time.nowInt() > base.getEndTime();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public void setBase(ActivityBaseConf base) {
        this.base = base;
    }

    public void init() {
        initTask();
        initScorePoint();
        initRewardConf();
    }

    private void initTask() {
        taskList = new ArrayList<SubActiveTask>();
        taskMap = new HashMap<UserPromoteActiveTaskType, SubActiveTask>();
        Element root = base.getXml().getRootElement().element("task_setting");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SubActiveTask task = new SubActiveTask();
            task.type = IdEnum.get(UserPromoteActiveTaskType.class, row.getCellByName("type").getInt());
            task.maxScore = row.getCellByName("max_score").getInt();
            task.pic = row.getCellByName("pic").getString();
            taskList.add(task);
            taskMap.put(task.type, task);
        }

    }

    private void initScorePoint() {
        Element root = base.getXml().getRootElement().element("rule");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            ScorePoint point = new ScorePoint();
            point.type = IdEnum.get(UserPromoteActiveTaskType.class, row.getCellByName("task_type").getInt());
            point.count = row.getCellByName("count").getInt();
            point.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            point.point = row.getCellByName("point").getInt();
            if (taskMap.containsKey(point.type)) {
                taskMap.get(point.type).addScorePoint(point);
            }
        }

    }

    private void initRewardConf() {
        rewardConfs = new ArrayList<RewardConf>();
        Element root = base.getXml().getRootElement().element("reward_setting");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            RewardConf rewardConf = new RewardConf();
            rewardConf.rewards = ConfUtil.parseRewardStr(row.getCellByName("Reward").getString());
            rewardConf.score = row.getCellByName("rank_point").getInt();
            rewardConfs.add(rewardConf);
        }

    }

    public class SubActiveTask {
        public UserPromoteActiveTaskType type;
        public int maxScore;
        public String pic;
        public List<ScorePoint> points;

        public void addScorePoint(ScorePoint point) {
            if (points == null) {
                points = new ArrayList<ScorePoint>();
            }
            boolean isExist = false;
            for (ScorePoint p : points) {
                if (p.count == point.count && p.level == point.level) {
                    p.point = point.point;
                }
            }
            if (!isExist) {
                points.add(point);
            }
        }

        public int getScore(int level, int count) {
            for (ScorePoint point : points) {
                if (level == point.level) {
                    return count / point.count * point.point;
                }
            }
            return 0;
        }

        public Object[] getDescParams() {
            List<Object> paramsList = new ArrayList<Object>();
            for (ScorePoint point : points) {
                if (type == UserPromoteActiveTaskType.syntheticMaterial) {
                    paramsList.add(point.level + 1);
                    paramsList.add(point.point);

                } else {
                    paramsList.add(point.count);
                    paramsList.add(point.point);                   
                }
            }
            return paramsList.toArray();
        }
    }

    public class ScorePoint {
        public UserPromoteActiveTaskType type;
        public int count;
        public int level;
        public int point;

    }

    public class RewardConf {
        public int score;
        public List<Reward> rewards;

    }

    public SubActiveTask getSubTask(UserPromoteActiveTaskType type) {
        for (SubActiveTask task : this.taskList) {
            if (task.type == type) {
                return task;
            }
        }
        return null;
    }

    public List<RewardConf> getRewardConfs() {
        return rewardConfs;
    }

    public RewardConf getReward(int score) {
        for (RewardConf conf : rewardConfs) {
            if (conf.score == score) {
                return conf;
            }
        }
        return null;
    }

    public void setRewardConfs(List<RewardConf> rewardConfs) {
        this.rewardConfs = rewardConfs;
    }

    public List<SubActiveTask> getTaskList() {
        return taskList;
    }

    public void setTaskList(List<SubActiveTask> taskList) {
        this.taskList = taskList;
    }

}
