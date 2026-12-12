package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivitySurpriseBoxState;
import com.camelgames.doomsdayserver.bean.activity.common.SurpriseBoxActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurpriseBoxActivity;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class SurpriseBoxService {

    public static SurpriseBoxService instance;
    public static SurpriseBoxService getInstance() { return instance; }

    private GameStorageManager storageManager;

    public SurpriseBoxService() { instance = this; }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(EntryObject entryObject) {
        getStorageManager().create(entryObject);
    }

    public void update(EntryObject entryObject) {
        getStorageManager().update(entryObject);
    }

    public void processLogin(UserInfo user) {
        recordTaskProgress(user.getId(), TaskTypeEnum.LOGIN, 1);
    }

    public ActivitySurpriseBoxState getActivityState(long activityId) {
        return getStorageManager().get(ActivitySurpriseBoxState.class, activityId);
    }

    public UserSurpriseBoxActivity getUserActivity(long userId, long activityId) {
        UserSurpriseBoxActivity userSurpriseBoxActivity = ActivityService.instance.getUserActivityByActivityId(UserSurpriseBoxActivity.class, userId, activityId);
        if (userSurpriseBoxActivity == null) {
            userSurpriseBoxActivity = new UserSurpriseBoxActivity();
            userSurpriseBoxActivity.setActivityId(activityId);
            userSurpriseBoxActivity.setUserId(userId);
            userSurpriseBoxActivity.setOpenGate(false);
            userSurpriseBoxActivity.setJump(false);
            userSurpriseBoxActivity.setFinish(false);
            userSurpriseBoxActivity.setFinishTime(0);
            userSurpriseBoxActivity.setLastPopTime(0);
            ActivityService.instance.create(userSurpriseBoxActivity);
        }
        return userSurpriseBoxActivity;
    }

    public void recordTaskProgress(long userId, TaskTypeEnum type, int num) {
        recordTask(userId, type, num);
        SurpriseBoxNewService.getInstance().recordTaskProgress(userId, type, num);
    }

    private void recordTask(long userId, TaskTypeEnum type, int num) {
        SurpriseBoxActivityConf conf = SurpriseBoxActivityManager.instance.getCurrentActConf();
        if (conf != null && conf.getSubTaskTypeConfMap().containsKey(type.id())) {
            int taskId = conf.getSubTaskTypeConfMap().get(type.id());
            UserSurpriseBoxActivity userSurpriseBoxActivity = getUserActivity(userId, conf.id());
            if (userSurpriseBoxActivity.isUnfinished(taskId)) {
                userSurpriseBoxActivity.addNum(taskId, num);
                int newNum = userSurpriseBoxActivity.getCount().get(taskId);
                SurpriseBoxActivityConf.SubTaskConf subTaskConf = conf.getSubTaskConfMap().get(taskId);
                if (newNum >= subTaskConf.getRequireNum()) {
                    userSurpriseBoxActivity.finishTask(taskId);
                }
                ActivityService.instance.update(userSurpriseBoxActivity);
                CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
            }
        }
    }

    public List<Long> finishActivity(ActivitySurpriseBoxState state, List<Long> userIds) {
        SurpriseBoxActivityConf conf = SurpriseBoxActivityManager.instance.getActById(state.getActivityId());
        if (conf == null) {
            state.setSendMail(true);
            state.setSendMailTime(Time.nowInt());
            update(state);
            LoggerService.error("finish activity error! can not find surprise box activity {} conf", state.getActivityId());
            return null;
        }
        if (userIds == null) {
            userIds = (List<Long>) this.storageManager.getDbTool().getJdbcTemplate().queryForList(
                    "select user_id from " + new UserSurpriseBoxActivity().getEntryTableName() + " where activity_id=? and finish=0",
                    new Object[] { state.getActivityId() }, Long.class);
        }
        List<Long> needRemoveUsers = Lists.newArrayList();
        int maxCount = 100; //一个transaction处理的最多用户
        int count = 0;
        for (long userId : userIds) {
            needRemoveUsers.add(userId);
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            AtomicBoolean hasExpiredItem = new AtomicBoolean(false);
            finishActivity(conf, userId, hasExpiredItem);
            if (hasExpiredItem.get()) {
                break;
            }
            count++;
            if (count >= maxCount) {
                break;
            }
        }

        LoggerService.debug("finish surprise box activity {}, process {} user", state.getActivityId(), needRemoveUsers.size());
        userIds.removeAll(needRemoveUsers);
        if (userIds.size() == 0) {
            state.setSendMail(true);
            state.setSendMailTime(Time.nowInt());
            this.update(state);
        }
        return userIds;
    }

    private void finishActivity(SurpriseBoxActivityConf conf, long userId, AtomicBoolean hasExpireItem) {
        UserSurpriseBoxActivity userActivity = getUserActivity(userId, conf.id());
        if (userActivity.isFinish()) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<Reward> rewards = Lists.newArrayList();
        for (SurpriseBoxActivityConf.SubTaskConf subTaskConf : conf.getSubTaskConfMap().values()) {
            if (userActivity.isFinished(subTaskConf.getTaskId())) {
                LoggerService.debug("finish surprise box activity {} , user {}, taskId {} ", conf.id(), user.getId(), subTaskConf.getTaskId());
                for (Reward r : subTaskConf.getRewards()) {
                    RewardUtil.combine(rewards, r);
                }
                userActivity.reward(subTaskConf.getTaskId());
            }
        }

        hasExpireItem.set(false);
        SurpriseBoxActivityConf.SubChestReward subChestReward = conf.getSubChestReward();
        ItemInfo item = ItemService.instance.getItem(userId, subChestReward.getToken(), 0);
        if (item != null) {
            if (subChestReward.getExpired() > 0) {
                Reward r = new Reward(subChestReward.getExpired(), item.getCount());
                RewardUtil.combine(rewards, r);
                RewardService.getInstance().pay(user, new Reward(item.getGid(), item.getCount()));
                hasExpireItem.set(true);
                LoggerService.debug("finish surprise box activity {} , user {}, key {} count {} expired!", conf.id(), userId, r.getId(), r.getCount());
            } else {
                LoggerService.debug("finish surprise box activity {} , user {} , can not found expiredKeyGid!", conf.id(), userId);
            }
        }
        if (rewards.size() > 0) {
            if (subChestReward.getExpired() > 0) {
                List<Reward> newReward = Lists.newArrayList();
                for (Reward r : rewards) {
                    if (r.getId() == subChestReward.getToken()) {
                        newReward.add(new Reward(subChestReward.getExpired(), r.getCount()));
                        LoggerService.debug("finish surprise box activity {}, user {}, change key in email! key {}, count {} expired!", conf.id(), userId,
                                subChestReward.getExpired(), r.getCount());
                    } else {
                        newReward.add(r);
                    }
                }
                rewards = newReward;
            }
            String title = conf.getBase().getl10nText(conf.rewardMailTitle, user.getLanguage());
            String content = conf.getBase().getl10nText(conf.rewardMailContent, user.getLanguage());
            Mails.sendSurpriseBoxRewardMail(user, title, content, rewards);
            LoggerService.debug("finish surprise box activity {} user {}, expired rewards {}", conf.id(), userId, RewardUtil.to(rewards));
        } else {
            LoggerService.debug("finish surprise box activity {} user {}, no expired rewards!", conf.id(), userId);
        }
        userActivity.setFinish(true);
        userActivity.setFinishTime(Time.nowInt());
        this.update(userActivity);
    }

    public boolean canReward(long userId, SurpriseBoxActivityConf conf) {
        UserSurpriseBoxActivity userSurpriseBoxActivity = SurpriseBoxService.getInstance().getUserActivity(userId, conf.id());
        return userSurpriseBoxActivity.getStatus().values().stream().filter(e -> e == GameEnums.ActivityTaskStatus.finished.id()).findAny().isPresent();
    }

    public boolean needPopSurpriseBox(long userId) {
        SurpriseBoxActivityConf conf = SurpriseBoxActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            int days = Time.getDaysToNow(conf.getBase().getBeginTime());
            if (days < conf.getDays()) {
                UserSurpriseBoxActivity activity = SurpriseBoxService.instance.getUserActivity(userId, conf.id());
                if (activity.isOpenGate() && !Time.isSameDay(Time.nowLong(), activity.getLastPopTime())) {
                    return true;
                }
            }
        }
        return false;
    }

    public void popSurpriseBox(long userId) {
        SurpriseBoxActivityConf conf = SurpriseBoxActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserSurpriseBoxActivity activity = SurpriseBoxService.instance.getUserActivity(userId, conf.id());
            activity.setLastPopTime(Time.nowLong());
            update(activity);
        }
    }
}
