package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityTaskStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerLog;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerDBToolManager;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewFifthAnniversaryMileStone;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewFifthAnniversaryMileStoneTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerCharmReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerCharmRewardTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerItem;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class FifthAnniversaryGiveFlowerService {

    public static FifthAnniversaryGiveFlowerService instance;
    public static FifthAnniversaryGiveFlowerService getInstance() { return instance; }

    private GameStorageManager storageManager;

    public FifthAnniversaryGiveFlowerService() { instance = this; }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    private UserFifthAnniversaryGiveFlowerActivity queryUserFifthAnniversaryGiveFlowerActivity(long userId, long activityId) {
        List<UserFifthAnniversaryGiveFlowerActivity> userActivityList = this.storageManager.query(UserFifthAnniversaryGiveFlowerActivity.class, userId);
        for (UserFifthAnniversaryGiveFlowerActivity userActivity : userActivityList) {
            if (userActivity.getActivityId() == activityId) {
                return userActivity;
            }
        }
        return null;
    }

    public UserFifthAnniversaryGiveFlowerActivity getUserFifthAnniversaryGiveFlowerActivity(long userId, long activityId) {
        UserFifthAnniversaryGiveFlowerActivity activity = queryUserFifthAnniversaryGiveFlowerActivity(userId, activityId);
        if (activity == null) {
            activity = new UserFifthAnniversaryGiveFlowerActivity();
            activity.setUserId(userId);
            activity.setActivityId(activityId);
            activity.setTaskLevel(0);
            activity.setTaskNum(0);
            getStorageManager().create(activity);
        }
        return activity;
    }

    public void create(EntryObject entryObject) {
        getStorageManager().create(entryObject);
    }

    public void update(EntryObject entryObject) {
        getStorageManager().update(entryObject);
    }

    public List<Reward> takeMileStoneReward(UserInfo user, FifthAnniversaryGiveFlowerConf conf, int level) {
        UserFifthAnniversaryGiveFlowerActivity activity = getUserFifthAnniversaryGiveFlowerActivity(user.getId(), conf.id());
        List<Reward> takeRewards = Lists.newArrayList();
        List<FifthAnniversaryGiveFlowerConf.SubRewardConf> taskConfs = conf.getMileStoneRewards();
        taskConfs.forEach((e) -> {
            if (activity.getTaskLevel() > e.getDataLevel()) {
                if (!activity.isTaskRewarded(e.getLevel()) && e.getLevel() == level) {
                    takeRewards.addAll(e.getLevelRewards());
                    activity.rewardLevel(e.getLevel());
                }
            }
        });
        if (!takeRewards.isEmpty()) {
            RewardService.getInstance().giveRewards(user, takeRewards);
            update(activity);
        }
        return takeRewards;
    }

    public void addBuyNum(long userId, int buyNum, int payGid) {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserFifthAnniversaryGiveFlowerActivity activity = getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
            List<FifthAnniversaryGiveFlowerConf.SubRewardConf> subTaskConfs = conf.getMileStoneRewards();
            for (int i = 0; i < subTaskConfs.size(); i++) {
                FifthAnniversaryGiveFlowerConf.SubRewardConf subRewardConf = subTaskConfs.get(i);
                if (activity.getTaskLevel() == subRewardConf.getDataLevel()) {
                    int needNum = subRewardConf.getBuyNum();
                    int nowNum = activity.getTaskNum();
                    if (buyNum >= (needNum - nowNum)) {
                        buyNum -= (needNum - nowNum);
                        if (activity.getTaskLevel() <= conf.getMaxMileStoneLevel()) {
                            activity.setTaskLevel(activity.getTaskLevel() + 1);
                            activity.setTaskNum(0);
                        }
                    } else {
                        if (activity.getTaskLevel() <= conf.getMaxMileStoneLevel()) {
                            activity.setTaskNum(nowNum + buyNum);
                        }
                    }
                }
            }
            activity.addPayCount(payGid);
            FifthAnniversaryGiveFlowerService.instance.update(activity);
        }
    }

    public ViewFifthAnniversaryMileStone createViewMileStone(long userId, FifthAnniversaryGiveFlowerConf conf) {
        ViewFifthAnniversaryMileStone viewStone = new ViewFifthAnniversaryMileStone();
        List<ViewFifthAnniversaryMileStoneTask> views = Lists.newArrayList();
        UserFifthAnniversaryGiveFlowerActivity activity = getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
        Set<Integer> newTipsSet = conf.getNewTipsSet();
        Set<Integer> finishNewTips = activity.getFinishNewTips();
        for (FifthAnniversaryGiveFlowerConf.SubRewardConf mileStoneReward : conf.getMileStoneRewards()) {
            if (!mileStoneReward.getLevelRewards().isEmpty()) {
                ViewFifthAnniversaryMileStoneTask view = new ViewFifthAnniversaryMileStoneTask();
                view.level = mileStoneReward.getLevel();
                view.levelRewards = mileStoneReward.getLevelRewards();
                view.status = activity.isTaskRewarded(mileStoneReward.getLevel()) ? ActivityTaskStatus.rewarded.id() : ((activity.getTaskLevel() > mileStoneReward.getDataLevel() || (activity.getTaskLevel() == mileStoneReward.getDataLevel() && activity.getTaskNum() == mileStoneReward.getBuyNum()))? ActivityTaskStatus.finished.id() : ActivityTaskStatus.unfinished.id());
                if (conf.isShowNewTip() && newTipsSet.contains((mileStoneReward.getLevel()))) {
                    view.isNew = !finishNewTips.contains(mileStoneReward.getLevel());
                } else {
                    view.isNew = false;
                }
                view.shineRewards = mileStoneReward.getShineRewards();
                views.add(view);
            }
            if (mileStoneReward.getDataLevel() == activity.getTaskLevel()) {
                viewStone.buyNum = mileStoneReward.getBuyNum();
            }
        }
        viewStone.viewTasks = views;
        viewStone.currentLevel = activity.getTaskLevel();
        viewStone.currentNum = activity.getTaskNum();
        return viewStone;
    }

    public List<Reward> takeCharmReward(UserInfo user, FifthAnniversaryGiveFlowerConf conf, GiveFlowerUserScore giveFlowerUserScore, int level) {
        UserFifthAnniversaryGiveFlowerActivity activity = getUserFifthAnniversaryGiveFlowerActivity(user.getId(), conf.id());
        List<Reward> takeRewards = Lists.newArrayList();
        Map<Integer, FifthAnniversaryGiveFlowerConf.CharmRewardConf> taskConfs = conf.getCharmRewardConfMap();
        if (giveFlowerUserScore != null) {
            int score = giveFlowerUserScore.getFlowerScore();
            if (score > 0) {
                taskConfs.values().forEach((e) -> {
                    if (score >= e.getCharmNum()) {
                        if (!activity.isCharmRewarded(e.getLevel()) && e.getLevel() == level) {
                            takeRewards.addAll(e.getCharmRewards());
                            activity.charmRewardLevel(e.getLevel());
                        }
                    }
                });
                if (!takeRewards.isEmpty()) {
                    RewardService.getInstance().giveRewards(user, takeRewards);
                    update(activity);
                }
            }
        }
        return takeRewards;
    }

    public ViewGiveFlowerCharmReward createViewCharmReward(long userId, GiveFlowerUserScore giveFlowerUserScore, FifthAnniversaryGiveFlowerConf conf) {
        ViewGiveFlowerCharmReward viewStone = new ViewGiveFlowerCharmReward();
        List<ViewGiveFlowerCharmRewardTask> views = Lists.newArrayList();
        UserFifthAnniversaryGiveFlowerActivity activity = getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
        Set<Integer> newTipsSet = conf.getCharmNewTipsSet();
        Set<Integer> finishNewTips = activity.getFinishCharmNewTips();
        for (FifthAnniversaryGiveFlowerConf.CharmRewardConf charmRewardConf : conf.getCharmRewardConfMap().values()) {
            if (!charmRewardConf.getCharmRewards().isEmpty()) {
                ViewGiveFlowerCharmRewardTask view = new ViewGiveFlowerCharmRewardTask();
                view.level = charmRewardConf.getLevel();
                view.charmNum = charmRewardConf.getCharmNum();
                view.levelRewards = charmRewardConf.getCharmRewards();
                view.status = activity.isCharmRewarded(charmRewardConf.getLevel()) ? 1 : 0;
                if (conf.isShowNewTip() && newTipsSet.contains((charmRewardConf.getLevel()))) {
                    view.isNew = !finishNewTips.contains(charmRewardConf.getLevel());
                } else {
                    view.isNew = false;
                }
                views.add(view);
            }
        }
        viewStone.viewTasks = views;
        viewStone.currentScore = giveFlowerUserScore != null ? giveFlowerUserScore.getFlowerScore() : 0;
        return viewStone;
    }

    public void removeNewTips(long userId, List<Integer> removeIds, int param) {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf != null && conf.isShowNewTip()) {
            UserFifthAnniversaryGiveFlowerActivity userAct = getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
            if (userAct != null) {
                Set<Integer> newTipsSet = conf.getNewTipsSet();
                Set<Integer> finishNewTips = userAct.getFinishNewTips();
                if (param == 1) {
                    newTipsSet = conf.getCharmNewTipsSet();
                    finishNewTips = userAct.getFinishCharmNewTips();
                }
                for (Integer removeId : removeIds) {
                    if (newTipsSet.contains(removeId)) {
                        finishNewTips.add(removeId);
                    }
                }
                update(userAct);
            }
        }
    }

    public List<ViewGiveFlowerItem> getViewGiveFlowerItem(FifthAnniversaryGiveFlowerConf conf) {
        List<ViewGiveFlowerItem> views = Lists.newArrayList();
        for (FifthAnniversaryGiveFlowerConf.GiftConf value : conf.getGiftConfs()) {
            ViewGiveFlowerItem view = new ViewGiveFlowerItem();
            view.gid = value.getGroupId();
            view.cost = value.getCost();
            view.costItemGid = value.getCostItemGid();
            view.charm = value.getCharm();
            view.iconName = value.getIconName();
            view.notice = value.getNotice();
            views.add(view);
        }
        return views;
    }

    public boolean canReward(long userId, FifthAnniversaryGiveFlowerConf conf) {
        UserFifthAnniversaryGiveFlowerActivity activity = getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
        List<FifthAnniversaryGiveFlowerConf.SubRewardConf> taskConfs = conf.getMileStoneRewards();
        for (FifthAnniversaryGiveFlowerConf.SubRewardConf taskConf : taskConfs) {
            if ((activity.getTaskLevel() > taskConf.getDataLevel() || (activity.getTaskLevel() == taskConf.getDataLevel() && activity.getTaskNum() >= taskConf.getBuyNum()))
                    && !activity.isTaskRewarded(taskConf.getLevel()) && !taskConf.getLevelRewards().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean canCharmReward(long userId, FifthAnniversaryGiveFlowerConf conf) {
        GiveFlowerUserScore giveFlowerUserScore = GiveFlowerDBToolManager.instance.getGiveFlowerUserScore(userId, conf.id());
        if (giveFlowerUserScore != null && giveFlowerUserScore.getFlowerScore() > 0) {
            int score = giveFlowerUserScore.getFlowerScore();
            UserFifthAnniversaryGiveFlowerActivity activity = getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
            for (FifthAnniversaryGiveFlowerConf.CharmRewardConf charmRewardConf : conf.getCharmRewardConfMap().values()) {
                if (score >= charmRewardConf.getCharmNum() && !activity.isCharmRewarded(charmRewardConf.getLevel())) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean haveNewTips(long userId, FifthAnniversaryGiveFlowerConf conf, boolean charm) {
        UserFifthAnniversaryGiveFlowerActivity userAct = getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
        if (charm) {
            Set<Integer> charmSubSet = GameUtility.computeSetSubtraction(conf.getCharmNewTipsSet(), userAct.getFinishCharmNewTips());
            return !charmSubSet.isEmpty();
        } else {
            Set<Integer> subSet = GameUtility.computeSetSubtraction(conf.getNewTipsSet(), userAct.getFinishNewTips());
            return !subSet.isEmpty();
        }
    }

    public List<Integer> getTips(long userId, FifthAnniversaryGiveFlowerConf conf) {
        List<Integer> tips = Lists.newArrayList();
        if (FifthAnniversaryGiveFlowerService.getInstance().canReward(userId, conf)) {
            tips.add(GameEnums.GiveFlowerTipType.MileStone.id());
        }
        if (GiveFlowerDBToolManager.instance.haveNewNotice(conf.id(), userId)) {
            tips.add(GameEnums.GiveFlowerTipType.Record.id());
        }
        if (FifthAnniversaryGiveFlowerService.getInstance().canCharmReward(userId, conf)) {
            tips.add(GameEnums.GiveFlowerTipType.Charm.id());
        }
        if (haveNewTips(userId, conf, false)) {
            tips.add(GameEnums.GiveFlowerTipType.MileStoneNew.id());
        }
        if (haveNewTips(userId, conf, true)) {
            tips.add(GameEnums.GiveFlowerTipType.CharmNew.id());
        }
        return tips;
    }

    public void addGiveFlowerLog(long activityId, ViewUserSimple viewUser, ViewUserSimple viewGiveUser, int effectId, int count, int score) {
        UserFifthAnniversaryGiveFlowerLog log = new UserFifthAnniversaryGiveFlowerLog();
        log.setActivityId(activityId);
        log.setLogType(1);
        log.setUserId(viewUser.id);
        log.setUserServerId(viewUser.serverId);
        log.setGiveUserId(viewGiveUser.id);
        log.setGiveUserServerId(viewGiveUser.serverId);
        log.setEffectId(effectId);
        log.setCount(count);
        log.setScore(score);
        log.setGiveTime(Time.nowInt());
        create(log);
    }

    public void addGiveFlowerRankLog(long activityId, UserInfo user, int flowerRank, int giveFlowerRank) {
        UserFifthAnniversaryGiveFlowerLog log = new UserFifthAnniversaryGiveFlowerLog();
        log.setActivityId(activityId);
        log.setLogType(2);
        log.setUserId(user.getId());
        log.setUserServerId(user.getFromServerId());
        log.setFlowerRank(flowerRank);
        log.setGiveFlowerRank(giveFlowerRank);
        log.setGiveTime(Time.nowInt());
        create(log);
    }
}
