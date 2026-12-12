package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class NewBattlePassActivityConf {

    protected ActivityBaseConf base;
    //所有任务列表
    protected List<NewBattlePassTaskConf> taskConfs;

    protected Map<Integer, NewBattlePassTaskConf> taskMap;
    //按照gid分类的列表，用于快速查询
    protected Map<Integer, List<NewBattlePassTaskConf>> requireTypeTaskMap;

    //按照groupid分类的列表，用于快速查询
    protected Map<Integer, List<NewBattlePassTaskConf>> groupTaskMap;

    public int endDisplayDay;
    
    protected int validDay;
    
    protected int addQueueDay;
    
    public final static String expiredMailTitle = "3";
    public final static String expiredMailContent = "4";
    
    public NewBattlePassActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseTimeConf(); //有效时间配置
        parseTaskConf(); //不同奖励任务的积分配置
    }

    private void parseTimeConf() {
        Element root = base.getXml().getRootElement().element("time");
        Element child = (Element)root.elements().get(0);
        Row row = new Row(child);
        endDisplayDay = row.getInt("time1");
        this.validDay = row.getInt("time2", 0);
        this.addQueueDay = row.getInt("time3", 0);
    }

    private void parseTaskConf() {
        taskConfs = Lists.newArrayList();
        taskMap = Maps.newHashMap();
        requireTypeTaskMap = Maps.newTreeMap();
        groupTaskMap = Maps.newTreeMap();
        Element root = base.getXml().getRootElement().element("rules");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);

            NewBattlePassTaskConf conf = new NewBattlePassTaskConf();
            conf.taskId = row.getInt("taskid");
            conf.groupId = row.getInt("groupid");
            conf.requireType = row.getInt("requireType");
            conf.targetGid = row.getInt("targetGid",0);
            conf.targetLevel = row.getInt("targetLevel",0);
            conf.targetCount = row.getInt("targetCount");
            conf.groupTitleId = row.getString("grouptitleid");
            conf.taskName = row.getString("taskname");
            conf.taskContent = row.getString("tasktext");
            conf.reward_1 = ConfUtil.parseRewardStr(row.getString("reward_1"));
            conf.reward_1 = Collections.unmodifiableList(conf.reward_1);
            conf.reward_2 = ConfUtil.parseRewardStr(row.getString("reward_2"));
            conf.reward_2 = Collections.unmodifiableList(conf.reward_2);
            taskConfs.add(conf);
            taskMap.put(conf.getTaskId(), conf);
            List<NewBattlePassTaskConf> list = requireTypeTaskMap.get(conf.requireType);
            if (list == null) {
                list = Lists.newArrayList();
                requireTypeTaskMap.put(conf.requireType, list);
            }
            list.add(conf);
            
            List<NewBattlePassTaskConf> groupList = groupTaskMap.get(conf.requireType);
            if (groupList == null) {
                groupList = Lists.newArrayList();
                groupTaskMap.put(conf.requireType, groupList);
            }
            groupList.add(conf);
        }
        taskConfs = Collections.unmodifiableList(taskConfs);
        for (Integer gid : requireTypeTaskMap.keySet()) {
            requireTypeTaskMap.put(gid, Collections.unmodifiableList(requireTypeTaskMap.get(gid)));
        }
        for (Integer gid : groupTaskMap.keySet()) {
            groupTaskMap.put(gid, Collections.unmodifiableList(groupTaskMap.get(gid)));
        }
    }

    public class NewBattlePassTaskConf {
        protected int taskId;
        protected int groupId;
        protected int requireType;
        protected int targetGid;
        protected int targetLevel;
        protected int targetCount;
        protected String groupTitleId;
        protected String taskName;
        protected String taskContent;
        protected List<Reward> reward_1;
        protected List<Reward> reward_2;
        public int getTaskId() {
            return taskId;
        }
        public void setTaskId(int taskId) {
            this.taskId = taskId;
        }
        public int getGroupId() {
            return groupId;
        }
        public void setGroupId(int groupId) {
            this.groupId = groupId;
        }
        public int getRequireType() {
            return requireType;
        }
        public void setRequireType(int requireType) {
            this.requireType = requireType;
        }
        public int getTargetGid() {
            return targetGid;
        }
        public void setTargetGid(int targetGid) {
            this.targetGid = targetGid;
        }
        public int getTargetLevel() {
            return targetLevel;
        }
        public void setTargetLevel(int targetLevel) {
            this.targetLevel = targetLevel;
        }
        public int getTargetCount() {
            return targetCount;
        }
        public void setTargetCount(int targetCount) {
            this.targetCount = targetCount;
        }
        public String getGroupTitleId() {
            return groupTitleId;
        }
        public void setGroupTitleId(String groupTitleId) {
            this.groupTitleId = groupTitleId;
        }
        public String getTaskName() {
            return taskName;
        }
        public void setTaskName(String taskName) {
            this.taskName = taskName;
        }
        public String getTaskContent() {
            return taskContent;
        }
        public void setTaskContent(String taskContent) {
            this.taskContent = taskContent;
        }
        public List<Reward> getReward_1() {
            return reward_1;
        }
        public void setReward_1(List<Reward> reward_1) {
            this.reward_1 = reward_1;
        }
        public List<Reward> getReward_2() {
            return reward_2;
        }
        public void setReward_2(List<Reward> reward_2) {
            this.reward_2 = reward_2;
        }
        
        
    }

    public long getId() {
        return base.getId();
    }

    public boolean isValid() {
        return this.getBase().isValid();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        return null;
    }

    public List<NewBattlePassTaskConf> getTaskConfs() {
        return taskConfs;
    }

    public Map<Integer, NewBattlePassTaskConf> getTaskMap() {
        return taskMap;
    }

    public Map<Integer, List<NewBattlePassTaskConf>> getRequireTypeTaskMap() {
        return requireTypeTaskMap;
    }

    public Map<Integer, List<NewBattlePassTaskConf>> getGroupTaskMap() {
        return groupTaskMap;
    }

    public int getEndDisplayDay() {
        return endDisplayDay;
    }

    public int getValidDay() {
        return validDay;
    }

    public int getAddQueueDay() {
        return addQueueDay;
    }
    
}
