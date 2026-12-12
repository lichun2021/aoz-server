package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPromoteTaskActivity;
import com.camelgames.doomsdayserver.bean.UserPromoteTaskScore;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.UserPromoteTaskActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.UserPromoteTaskActivityConf.RewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.UserPromoteTaskActivityConf.SubActiveTask;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRuleMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.UserPromoteSubTaskMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.UserPromoteTaskActivityMessage;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class UserPromoteTaskActivityManager extends ActivityManager {
    public static UserPromoteTaskActivityManager instance;

    public UserPromoteTaskActivityManager() {
        instance = this;
    }

    protected List<UserPromoteTaskActivityConf> activityList = new ArrayList<UserPromoteTaskActivityConf>();
    protected ConcurrentHashMap<Long, UserPromoteTaskActivityConf> activityConfMap = new ConcurrentHashMap<Long, UserPromoteTaskActivityConf>();

    protected ConcurrentHashMap<Long, UserPromoteTaskActivityConf> addMap = new ConcurrentHashMap<Long, UserPromoteTaskActivityConf>();
    // 存储oldconf,用于比较和newConf的不同
    protected ConcurrentHashMap<Long, UserPromoteTaskActivityConf> updateMap = new ConcurrentHashMap<Long, UserPromoteTaskActivityConf>();
    protected ConcurrentHashMap<Long, UserPromoteTaskActivityConf> deleteMap = new ConcurrentHashMap<Long, UserPromoteTaskActivityConf>();

    public ActivityType getType() {
        return ActivityType.UserPromoteActiveTask;
    }

    @Override
    public void checkStatus() {
        int now = Time.nowInt();
        int timeBeforeOneMin = now - 60;
        for (UserPromoteTaskActivityConf conf : activityList) {
            if (conf.timeIsInActivity(timeBeforeOneMin) && !conf.timeIsInActivity(now)) {
                sendActRemove(conf.getBase().getId());
                deleteMap.put(conf.getBase().getId(), conf);
            }

            // 检查1分钟前未生效,但是现在生效的活动,下推配置
            if (!conf.timeIsInActivity(timeBeforeOneMin) && conf.timeIsInActivity(now)) {
                syncCreateActivityExhibition(conf);
            }
        }

        // 增加了新活动
        for (UserPromoteTaskActivityConf conf : addMap.values()) {
            if (conf.timeIsInActivity(Time.nowInt())) {
                syncCreateActivityExhibition(conf);
            }
        }

        // 修改活动属性
        for (UserPromoteTaskActivityConf oldConf : updateMap.values()) {
            UserPromoteTaskActivityConf currentConf = getActivityById(oldConf.getBase().getId());
            if (currentConf == null) {
                syncDeleteActivityExhibition(oldConf);
                continue;
            } else {
                // 生效到不生效
                if (!currentConf.timeIsInActivity(Time.nowInt()) && oldConf.timeIsInActivity(Time.nowInt())) {
                    syncDeleteActivityExhibition(oldConf);
                } else if (!oldConf.timeIsInActivity(Time.nowInt()) && currentConf.timeIsInActivity(Time.nowInt())) {
                    // 不生效到生效
                    syncCreateActivityExhibition(currentConf);
                } else if (currentConf.timeIsInActivity(Time.nowInt())) {
                    // 一致生效
                    syncUpdateActivityExhibition(oldConf);
                }
            }
        }

        // 对应将状态改为审核状态
        for (UserPromoteTaskActivityConf oldConf : deleteMap.values()) {
            syncDeleteActivityExhibition(oldConf);
        }

        deleteMap.clear();
        addMap.clear();
        updateMap.clear();

    }

    private void finishedLoad() {
        List<UserPromoteTaskActivityConf> tList = new ArrayList<UserPromoteTaskActivityConf>();
        for (UserPromoteTaskActivityConf conf : activityList) {
            if (!activityConfMap.containsKey(conf.getBase().getId()) && conf.isFinished()) {
                tList.add(conf);
            }
        }
        tList.addAll(activityConfMap.values());
        activityList = tList;
    }

    private UserPromoteTaskActivityConf getActivityById(long activityId) {
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getBase().getId() == activityId) {
                return activityList.get(i);
            }
        }
        return null;
    }

    private void syncDeleteActivityExhibition(UserPromoteTaskActivityConf conf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, conf.getBase().getId());
        }
    }

    private void syncUpdateActivityExhibition(UserPromoteTaskActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = conf.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addUpdateView(userId, item);
            }
        }

    }

    private void syncCreateActivityExhibition(UserPromoteTaskActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = conf.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        UserPromoteTaskActivityConf conf = new UserPromoteTaskActivityConf();
        conf.setBase(newConf);
        conf.init();
        if (!activityConfMap.containsKey(conf.getBase().getId())) {
            addMap.put(newConf.getId(), conf);
        } else {
            updateMap.put(newConf.getId(), activityConfMap.get(conf.getBase().getId()));
        }
        activityConfMap.put(conf.getBase().getId(), conf);
        finishedLoad();
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (activityConfMap.containsKey(activityConfId)) {
            deleteMap.put(activityConfId, activityConfMap.get(activityConfId));
            activityConfMap.remove(activityConfId);
            sendActRemove(activityConfId);
            finishedLoad();
        }

        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        UserPromoteTaskActivityConf conf = new UserPromoteTaskActivityConf();
        conf.setBase(newConf);
        conf.init();
        if (!activityConfMap.containsKey(conf.getBase().getId())) {
            addMap.put(newConf.getId(), conf);
        } else {
            updateMap.put(newConf.getId(), conf);
        }
        activityConfMap.put(conf.getBase().getId(), conf);
        finishedLoad();
        return true;
    }


    public void sendActRemove(long activityId) {

    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (UserPromoteTaskActivityConf conf : activityList) {
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible()) {

                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(language);
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;

    }

    public UserPromoteTaskActivityConf getValidActivityConf() {
        for (UserPromoteTaskActivityConf conf : activityList) {
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible()) {
                return conf;
            }
        }
        return null;
    }

    public UserPromoteTaskActivityConf geActivityConf(long activityId) {
        return this.activityConfMap.get(activityId);
    }

    public void addUserPromoteTaskActivityLevelCountScore(UserInfo user, UserPromoteActiveTaskType taskType, int level, int count) {
        try {
            if (user == null) {
                return;
            }
            UserPromoteTaskActivityConf conf = getValidActivityConf();
            if (conf == null) {
                return;
            }
            SubActiveTask task = conf.getSubTask(taskType);
            if (task == null) {
                return;
            }
            int score = task.getScore(level, count);
            if (score > 0) {
                addUserPromoteTaskActivityScore(user, conf.getBase().getId(), taskType, task.maxScore, score);
            }
        } catch (Exception e) {
            LoggerService.error("addUserPromoteTaskActivity score error user=" + (user != null ? user.getId() : "-1"), e);
        }
    }

    public void addkillSoldierPowerLoseScore(Map<Long, Map<Integer, Integer>> killSoliderMap) {
        for (Long userId : killSoliderMap.keySet()) {
            int power = WarriorConfManager.getInstance().getWarriorPower(killSoliderMap.get(userId));
            UserInfo user = AccountService.instance.getUserInfo(userId);
            addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.killPower, power);
        }
    }

    public void addUserPromoteTaskActivityScore(UserInfo user, UserPromoteActiveTaskType taskType, int count) {
        addUserPromoteTaskActivityLevelCountScore(user, taskType, 0, count);
    }

    private UserPromoteTaskScore addUserPromoteTaskActivityScore(UserInfo user, long activityId, UserPromoteActiveTaskType taskType, int maxScore, int score) {
        UserPromoteTaskActivity activityData = ActivityService.instance.getUserPromoteTaskActivity(user, activityId);
        if (activityData == null) {
            activityData = new UserPromoteTaskActivity();
            activityData.setActivityId(activityId);
            activityData.setUserId(user.getId());
            ActivityService.instance.create(activityData);
        }
        UserPromoteTaskScore scoreObj = ActivityService.instance.getUserPromoteTaskActivityScore(user, activityId, taskType);
        if (scoreObj == null) {
            scoreObj = new UserPromoteTaskScore();
            scoreObj.setUserId(user.getId());
            scoreObj.setActivityId(activityId);
            scoreObj.setTaskType(taskType);
            ActivityService.instance.create(scoreObj);
        }
        if (scoreObj.getScore() >= maxScore) {
            return scoreObj;
        }
        if (scoreObj.getScore() + score > maxScore) {
            scoreObj.setScore(maxScore);
        } else {
            scoreObj.setScore(scoreObj.getScore() + score);
        }
        ActivityService.instance.update(scoreObj);
        activityData.setScore(ActivityService.instance.getUserPromoteTaskActivityScore(user, activityId));
        ActivityService.instance.update(activityData);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return scoreObj;

    }

    public UserPromoteTaskActivityMessage getTaskMessage(UserInfo user, long activityId) {
        UserPromoteTaskActivityMessage message = new UserPromoteTaskActivityMessage();
        UserPromoteTaskActivityConf conf = activityConfMap.get(activityId);
        if (conf == null) {
            return null;
        }
        message.id = conf.getBase().getId();
        message.endTime = conf.getBase().getEndTime();
        message.startTime = conf.getBase().getBeginTime();
        message.icon = conf.getBase().getIcon();
        List<ActivityRuleMessage> ruleList = Lists.newArrayList();
        for (RewardConf rc : conf.getRewardConfs()) {
            ActivityRuleMessage rule = new ActivityRuleMessage();
            rule.rewards = rc.rewards;
            rule.target = rc.score;
            ruleList.add(rule);
        }
        message.rules = ruleList;
        message.title = conf.getBase().getTitle(user.getLanguage());
        message.desc = conf.getBase().getContent(user.getLanguage());
        UserPromoteTaskActivity actData = ActivityService.instance.getUserPromoteTaskActivity(user, activityId);
        message.score = actData == null ? 0 : actData.getScore();
        message.sendRewards = actData == null ? new ArrayList<Integer>() : actData.getRewards();
        message.type = conf.getBase().getType().id();

        List<UserPromoteTaskScore> subTaskScoreList = ActivityService.instance.getUserPromoteTaskActivityScores(user, activityId);
        List<UserPromoteSubTaskMessage> subTaskMessageList = new ArrayList<UserPromoteSubTaskMessage>();
        for (SubActiveTask task : conf.getTaskList()) {
            UserPromoteSubTaskMessage subTaskMessage = new UserPromoteSubTaskMessage();
            subTaskMessage.id = task.type.id();
            subTaskMessage.maxScore = task.maxScore;
            subTaskMessage.icon = task.pic;
            for (UserPromoteTaskScore scoreObj : subTaskScoreList) {
                if (task.type == scoreObj.getTaskType()) {
                    subTaskMessage.score = scoreObj.getScore();
                    break;
                }
            }
            subTaskMessage.title = conf.getBase().getl10nText("subTitle" + task.type.id(), user.getLanguage());
            subTaskMessage.desc = conf.getBase().getl10nText("subContent" + task.type.id(), user.getLanguage(), task.getDescParams());
            subTaskMessageList.add(subTaskMessage);
        }
        message.subActivity = subTaskMessageList;
        return message;
    }

    public List<Long> getTaskCanRewardCount(UserInfo user) {
        List<Long> rewardCountList = new ArrayList<Long>();
        UserPromoteTaskActivityConf conf = getValidActivityConf();
        if (conf == null) {
            return rewardCountList;
        }
        rewardCountList.add(conf.getBase().getId());
        UserPromoteTaskActivity actData = ActivityService.instance.getUserPromoteTaskActivity(user, conf.getBase().getId());
        int canRewardCount = 0;
        if (actData != null) {
            List<RewardConf> confList = conf.getRewardConfs();
            for (RewardConf rc : confList) {
                if (actData.getScore() >= rc.score && !actData.getRewards().contains(rc.score)) {
                    canRewardCount++;
                }
            }
        }
        rewardCountList.add(new Long(canRewardCount));
        return rewardCountList;
    }
}
