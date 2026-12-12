package com.camelgames.doomsdayserver.bean.activity.cycle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.CycleGroupActivityTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.CycleGroupActivityConfMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.CycleGroupSubActvity;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityRankRewards;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.tools.Time;

/**
 * 循环组活动
 */
public class CycleGroupRankActivityConf {
    private static final String subTaskPr = "15"; // 子活动标题前缀
    public static final String scoreMailTitle = "16";
    public static final String scoreMailContent = "17";
    public static final String rankMailTitle = "18";
    public static final String rankMailContent = "19";
    public static final String groupRankMailContent = "20";

    public static final String broadcast_task1 = "broadcast_task1";
    public static final String broadcast_next_task = "broadcast_next_task";
    public static final String group_broadcast_title = "group_broadcast_title";
    public static final String group_broadcast_content = "group_broadcast_content";

    private int ProtectTime = 7;
    protected ActivityBaseConf base;
    // <groupId,taskIds>
    private List<GroupConf> groups = new ArrayList<GroupConf>();

    private Map<Integer, GroupConf> groupMap = new HashMap<Integer, GroupConf>();
    // taskId,task
    private Map<Integer, SubActivityConf> subActivityMap = new HashMap<Integer, SubActivityConf>();

    private List<ActivityRankRewardConf> rankingReward = new ArrayList<ActivityRankRewardConf>();
    // groupId,ActivityRankRewardConf
    private Map<Integer, List<ActivityRankRewardConf>> totalRankReward = new HashMap<Integer, List<ActivityRankRewardConf>>();

    private ActivityState activityState;

    protected String icon;

    public long getId() {
        return base.getId();
    }

    public static int getWeekTime() {
        return 7 * 3600 * 24;
    }

    public static int getNexrPreViewTimes() {
        return getWeekTime() * 2 - 1 * 3600 * 24;
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public void setBase(ActivityBaseConf base) {
        this.base = base;
    }

    public int getProtectTime() {
        return ProtectTime * 24 * 3600;
    }

    /**
     * 在指定的时间内进行统计是合法的
     */
    public boolean isGroupValid() {
        if (!isOpend()) {
            return false;
        }
        GroupConf group = getCurrentGroup();
        if (group.taskIsValid() && Time.nowInt() <= activityState.getStartTime() + getGroupValidTime(group)) {
            return true;
        }
        return false;

    }

    public boolean isOpend() {
        if (this.activityState != null && this.activityState.isStarted() && this.base.isValid() && this.base.isEnable()) {
            return true;
        }
        return false;
    }

    /**
     * 当前活动是否处于可见周期内
     */
    // public boolean isViewValid() {
    // return Time.nowInt() >= base.beginTime - base.previewTime &&
    // Time.nowInt() <= base.endTime + base.endviewTime;
    // }

    public ActivityType getType() {
        return base.getType();
    }

    public void init() {
        loadProtectTime();
        loadSubActivitys();
        loadGroups();
        loadRankRewards();
        loadTaskPoints();
        // 临时屏蔽最强领主奖励
        loadTotalRankRewards();
    }

    private void loadProtectTime() {
        // 子任务
        Element root = base.getXml().getRootElement().element("open_time");
        List<Element> childElements = root.elements();
        Row row = new Row(childElements.get(0));
        this.ProtectTime = row.getCellByName("open_time").getInt();
    }

    private void loadSubActivitys() {
        // 子任务
        Element root = base.getXml().getRootElement().element("task");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            SubActivityConf task = new SubActivityConf();
            task.setId(row.getCellByName("id").getInt());
            int type = row.getCellByName("type").getInt();
            String titleTextId = row.getCellByName("name").getString();
            String descTextId = row.getCellByName("desc").getString();
            task.setTargetType(GameEnums.CycleGroupActivityTaskType.get(type));
            task.setTitleTextId(titleTextId);
            task.setDescTextId(descTextId);
            subActivityMap.put(task.getId(), task);
        }
        // 奖励
        childElements = base.getXml().getRootElement().element("task_rule").elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int id = row.getCellByName("id").getInt();
            if (!subActivityMap.containsKey(id)) {

            }
            SubActivityConf task = subActivityMap.get(id);
            SubActivityRuleConf rule = new SubActivityRuleConf(row);
            task.addRule(rule);
        }
        // /积分点数

    }

    private void loadGroups() {
        Element root = base.getXml().getRootElement().element("run_cycles");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int groupId = row.getCellByName("group_id").getInt();
            GroupConf group = new GroupConf();
            group.setId(groupId);
            int usCount = row.getCellByName("count").getInt();
            int cnCount = row.getCellByName("cnCount").getInt(usCount);
            group.setCycleLimit(usCount, cnCount);
            groups.add(group);
            groupMap.put(groupId, group);
        }

        root = base.getXml().getRootElement().element("group_task");
        childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int groupId = row.getCellByName("group").getInt();
            if (!groupMap.containsKey(groupId)) {
                LoggerService.error("check group task error group ={} not exist", groupId);
                continue;
            }
            int taskId = row.getCellByName("task_id").getInt();
            int day = row.getCellByName("time").getInt();
            int isOrder = row.getCellByName("st").getInt(1);
            if (!subActivityMap.containsKey(taskId)) {
                LoggerService.error("check group task error group ={} task= {} not exist", groupId, taskId);
                continue;
            }
            groupMap.get(groupId).addAllTask(new SubActivityOrder(taskId, day, isOrder == 1));
        }
    }//

    private void loadRankRewards() {
        Element root = base.getXml().getRootElement().element("rank");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            ActivityRankRewardConf rconf = new ActivityRankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward);
            rankingReward.add(rconf);
        }

    }

    private void loadTaskPoints() {
        List<Element> childElements = base.getXml().getRootElement().element("point").elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int taskId = row.getCellByName("task_id").getInt();
            if (!subActivityMap.containsKey(taskId)) {

            }
            SubActivityConf task = subActivityMap.get(taskId);

            SubActivityPointConf point = new SubActivityPointConf(task.getTargetType(), row);
            task.addTaskPoint(point);
        }
    }

    private void loadTotalRankRewards() {
        Element root = base.getXml().getRootElement().element("total_rank");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int groupId = row.getCellByName("group_id").getInt();
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            try {
                ActivityRankRewardConf rconf = new ActivityRankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward);

                if (totalRankReward.containsKey(groupId)) {
                    totalRankReward.get(groupId).add(rconf);
                } else {
                    List<ActivityRankRewardConf> rList = new ArrayList<ActivityRankRewardConf>();
                    rList.add(rconf);
                    totalRankReward.put(groupId, rList);
                }
            } catch (Exception e) {
                LoggerService.error("load total reward error group=" + groupId + " indStr=" + indStr, e);
            }
        }
    }

    public GroupConf getCurrentGroup() {
        if (!this.isOpend()) {
            return null;
        }
        for (GroupConf group : groups) {
            if (activityState.getValue1() <= group.getCycleLimit()) {
                return group;
            }
        }
        return null;
    }

    public GroupConf getCurrentGroupConfByState() {
        return getGroupConfByActivityState(false);
    }

    public GroupConf getNextGroupConfByState() {
        return getGroupConfByActivityState(true);
    }

    private GroupConf getGroupConfByActivityState(boolean isNext) {
        if (activityState == null) {
            return null;
        } else {
            GroupConf retGroup = null;
            int cycleCount = activityState.getValue1();
            if (isNext) {
                cycleCount = cycleCount + 1;
            }
            for (GroupConf group : groups) {
                if (cycleCount <= group.getCycleLimit()) {
                    retGroup = group;
                    break;
                }
            }
            return retGroup;
        }
    }

    public int getCurrentGroupValidTime() {
        GroupConf group = getCurrentGroup();
        if (group == null) {
            return 0;
        }
        return getGroupValidTime(group);
    }

    public int getGroupValidTime(GroupConf group) {
        int time = 0;
        for (SubActivityOrder taskOrder : group.getRunTasks()) {
            time = time + taskOrder.getTime();
        }
        return time;
    }

    public int getGroupAllTaskTime(GroupConf group) {
        int time = 0;
        for (SubActivityOrder taskOrder : group.getAllTasks()) {
            time = time + taskOrder.getTime();
        }
        return time;
    }

    public ActivityState getActivityState() {
        return activityState;
    }

    public void setActivityState(ActivityState activityState) {
        this.activityState = activityState;
    }

    public SubActivityConf getSubActivity(int subId) {
        return subActivityMap.get(subId);
    }

    public List<ViewActivityRankRewards> getSubActivityRankRewars() {
        List<ViewActivityRankRewards> retList = new ArrayList<ViewActivityRankRewards>();
        for (ActivityRankRewardConf rConf : rankingReward) {
            ViewActivityRankRewards views = new ViewActivityRankRewards();
            views.startRank = rConf.startIndex;
            views.endRank = rConf.endIndex;
            views.rewards = rConf.rewards;
            retList.add(views);
        }
        return retList;
    }

    public List<ViewActivityRankRewards> getAllTotalRankRewards(GroupConf groupConf) {
        if (groupConf == null) {
            return new ArrayList<ViewActivityRankRewards>();
        }
        List<ViewActivityRankRewards> retList = new ArrayList<ViewActivityRankRewards>();
        List<ActivityRankRewardConf> rewardConfList = totalRankReward.get(groupConf.getId());
        if (rewardConfList != null) {
            for (ActivityRankRewardConf rConf : rewardConfList) {
                ViewActivityRankRewards views = new ViewActivityRankRewards();
                views.startRank = rConf.startIndex;
                views.endRank = rConf.endIndex;
                views.rewards = rConf.rewards;
                retList.add(views);
            }
        }
        return retList;
    }

    public SubActivityConf getSubActivityByCurrentTime() {
        GroupConf group = getCurrentGroup();
        long time = 0;
        for (SubActivityOrder taskOrder : group.getRunTasks()) {
            if (activityState.getStartTime() + time < Time.nowInt() && Time.nowInt() <= activityState.getStartTime() + time + taskOrder.getTime()) {
                SubActivityConf subAct = subActivityMap.get(taskOrder.getId());
                return subAct;
            }
            time = time + taskOrder.getTime();
        }
        return null;
    }

    public SubActivityConf getCurrentSubActivity() {
        if (!this.isOpend()) {
            return null;
        }
        GroupConf group = getCurrentGroup();
        int subId = activityState.getValue2();
        if (group.containsTask(subId)) {
            SubActivityConf subAct = subActivityMap.get(subId);
            return subAct;
        }
        return null;
    }

    public SubActivityConf getNextSubActivity() {
        if (!this.isOpend() || !this.isGroupValid()) {
            return null;
        }
        GroupConf group = getCurrentGroup();
        int subId = activityState.getValue2();

        SubActivityOrder order = group.getNextTask(subId);
        if (order != null) {
            return subActivityMap.get(order.getId());
        }
        return null;
    }

    public long getCurrentGroupSubActivityStartTime(int subActIndex) {
        GroupConf group = getCurrentGroup();
        return group.getSubActivityStartTime(subActIndex);

    }

    public long getCurrentGroupSubActivityEndTime(int subActIndex) {
        GroupConf group = getCurrentGroup();
        return group.getSubActivityEndTime(subActIndex);

    }

    public CycleGroupActivityConfMessage toMessage(WorldUser user) {
        if (!this.isGroupValid()) {
            return null;
        }
        CycleGroupActivityConfMessage message = new CycleGroupActivityConfMessage();
        message.id = base.getId();
        message.type = base.getType().id();
        if (icon != null) {
            message.icon = icon;
        } else if (base.getIcon() != null) {
            message.icon = base.getIcon();
        }
        message.title = base.getTitle(user.getLanguage());
        message.desc = base.getDesc(user.getLanguage());
        message.startTime = activityState.getStartTime();
        message.endTime = (activityState.getStartTime() + this.getCurrentGroupValidTime());
        // 屏蔽最强领主排名读取配置
        if (totalRankReward.containsKey(this.getCurrentGroup().getId())) {
            for (ActivityRankRewardConf rewardConf : totalRankReward.get(this.getCurrentGroup().getId())) {
                message.rankRewards.add(rewardConf.toMessage());
            }
        } else {
            LoggerService.error("cycle group rank activity get total rank reward is null groupId={}", this.getCurrentGroup().getId());
        }

        SubActivityConf subAct = this.getCurrentSubActivity();
        if (subAct != null) {
            message.subActivity.add(getSubActivityMessage(activityState, subAct, user));
        }
        message.weight = ActivityConfManager.instance.getActivityWeight(message.type);
        for (CycleGroupSubActvity subActivity : message.subActivity) {
            subActivity.weight = message.weight;
        }

        if (this.base.isRecommend()) {
            message.recommend = true;
        }

        // subAct = this.getNextSubActivity();
        // if (subAct != null) {
        // message.subActivity.add(getSubActivityMessage(activityState, subAct,
        // user));
        // }

        return message;
    }

    private CycleGroupSubActvity getSubActivityMessage(ActivityState cycle, SubActivityConf subActivity, WorldUser user) {
        CycleGroupSubActvity subActivityMessage = new CycleGroupSubActvity();
        GroupConf group = this.getCurrentGroup();
        subActivityMessage.startTime = (cycle.getStartTime() + group.getSubActivityStartTime(subActivity.getId()));
        subActivityMessage.endTime = (subActivityMessage.startTime + group.getSubActivityTime(subActivity.getId()));
        // subActivityMessage.icon = subActivity.
        subActivityMessage.taskId = subActivity.getId();
        subActivityMessage.taskType = subActivity.getTargetType().id();
        subActivityMessage.icon = base.getIcon();
        String title = base.getl10nText(subTaskPr, user.getLanguage());
        if (title == null) {
            title = "";
        }
        title = title + " " + cycle.getCycleGroupTaskIndex(subActivity.getId()) + "/" + (cycle.getCycleGroupTaskIds() == null ? 0 : cycle.getCycleGroupTaskIds().size());
        subActivityMessage.title = title + " " + base.getl10nText(subActivity.getTitleTextId(), user.getLanguage());
        subActivityMessage.desc = base.getl10nText(subActivity.getDescTextId(), user.getLanguage());
        SubActivityRuleConf rule = subActivity.getRule(CityService.instance.getCityLevel(user.getId()));
        subActivityMessage.tasks.add(rule.getRewards()[0].toMessage());
        subActivityMessage.tasks.add(rule.getRewards()[1].toMessage());
        subActivityMessage.tasks.add(rule.getRewards()[2].toMessage());

        for (ActivityRankRewardConf rewardConf : this.rankingReward) {
            subActivityMessage.rankRewards.add(rewardConf.toMessage());
        }
        for (SubActivityPointConf taskPoint : subActivity.getTaskPoints()) {
            subActivityMessage.scorePoints.add(taskPoint.toMessage());
        }

        return subActivityMessage;
    }

    public List<Reward> getRankingReward(int rank) {
        List<Reward> rewards = new ArrayList<Reward>();
        for (ActivityRankRewardConf rewardConf : this.rankingReward) {
            if (rewardConf.isCurrentReward(rank)) {
                for (Reward reward : rewardConf.rewards) {
                    rewards.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount()));
                }
            }
        }
        return rewards;
    }

    public List<Reward> getTotalReward(int groupId, int rank) {
        List<Reward> rewards = new ArrayList<Reward>();
        if (this.totalRankReward.containsKey(groupId)) {
            for (ActivityRankRewardConf rewardConf : totalRankReward.get(groupId)) {
                if (rewardConf.isCurrentReward(rank)) {
                    for (Reward reward : rewardConf.rewards) {
                        rewards.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount()));
                    }
                }
            }
        }
        return rewards;
    }

    // 为了不丢数据，
    public SubActivityConf getCurrentSubActivity(CycleGroupActivityTaskType type) {
        GroupConf conf = this.getCurrentGroup();
        long time = 0;
        for (SubActivityOrder taskOrder : conf.getRunTasks()) {
            if (activityState.getStartTime() + time - ActivityBaseConf.validTime < Time.nowInt()
                    && Time.nowInt() <= activityState.getStartTime() + time + taskOrder.getTime() + ActivityBaseConf.validTime) {
                SubActivityConf subAct = subActivityMap.get(taskOrder.getId());
                if (subAct.getTargetType() == type) {
                    return subAct;
                }

            }
            time = time + taskOrder.getTime();
        }
        return null;
    }

    public SubActivityConf getSubActivityByType(int typeId) {
        CycleGroupActivityTaskType type = CycleGroupActivityTaskType.get(typeId);
        for (SubActivityConf subConf : subActivityMap.values()) {
            if (subConf.getTargetType() == type) {
                return subConf;
            }
        }
        return null;
    }
}
