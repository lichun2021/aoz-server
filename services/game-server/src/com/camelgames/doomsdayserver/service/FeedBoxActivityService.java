package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.FeedBoxActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.FeedBoxActivityConf.FeedLevelConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFeedBoxActivity;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFeedItemToFeedBoxAct;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryFeedBoxAct;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnLockMojoLevelFeedBoxAct;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserFeedBoxAct;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.common.FeedBoxActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class FeedBoxActivityService {

    public static FeedBoxActivityService instance;

    private GameStorageManager storageManager;

    public FeedBoxActivityService() {
        instance = this;
    }

    public UserFeedBoxActivity findOrCreateInfo(long userId, long activityId) {
        List<UserFeedBoxActivity> infos = storageManager.query(UserFeedBoxActivity.class, userId);
        UserFeedBoxActivity uActivity = null;
        for (UserFeedBoxActivity info : infos) {
            if (info.getActivityId() == activityId) {
                uActivity = info;
                break;
            }
        }
        if (uActivity == null) {
            uActivity = new UserFeedBoxActivity();
            uActivity.setLevel(0);
            uActivity.setXp(0);
            uActivity.setUserId(userId);
            uActivity.setEnterTime(Time.nowLong());
            uActivity.setActivityId(activityId);
            this.createInfo(uActivity);
        }
        return uActivity;
    }

    public RPCQueryFeedBoxAct.Response queryFeedBox(UserInfo user, int activityId) {
        FeedBoxActivityConf conf = FeedBoxActivityManager.instance.getCurrentActivity();
        RPCQueryFeedBoxAct.Response rsp = new RPCQueryFeedBoxAct.Response();
        if (conf != null && conf.getId() == activityId) {
            rsp.feedItemConfs = conf.getAllFoodItemViewConf();
            rsp.levelConfs = conf.getAllLevelViewConf();
            rsp.subTasks = conf.getSubtasks(user.getLanguage());
            rsp.userActivityData = queryUserFeedBoxActView(user.getId(), activityId);
            rsp.helpText = conf.getBase().getContent(user.getLanguage());
            rsp.feedText = conf.getBase().getContent3("4", user.getLanguage());
            rsp.feedName = conf.getBase().getContent3("1010", user.getLanguage());
            rsp.rewardValue = conf.getBase().getRewardvalue();
        }
        return rsp;
    }

    public ViewUserFeedBoxAct queryUserFeedBoxActView(long userId, long activityId) {
        UserFeedBoxActivity uActivity = findOrCreateInfo(userId, activityId);
        ViewUserFeedBoxAct view = new ViewUserFeedBoxAct();
        view.level = uActivity.getLevel();
        view.xp = uActivity.getXp();
        view.unlockMojoLevel = uActivity.getUnlockMojoLevel();
        view.canRewardLevel = uActivity.getCanRewardLevel();
        view.canRewardUnlockedLevel = uActivity.getCanRewardUnlockLevel();
        return view;
    }

    public RPCFeedItemToFeedBoxAct.Response feed(UserInfo user, int itemGid, int itemCount, FeedBoxActivityConf conf) {
        RPCFeedItemToFeedBoxAct.Response rsp = new RPCFeedItemToFeedBoxAct.Response();
        UserFeedBoxActivity userActivity = findOrCreateInfo(user.getId(), conf.getId());

        List<Integer> expAndTimes = conf.getFeedExpAndTimes(itemGid, itemCount);
        List<Integer> expTimes = Lists.newArrayList();
        int addExp = 0;
        for (int i = 0; i < expAndTimes.size(); i += 2) {
            addExp += expAndTimes.get(i) * expAndTimes.get(i + 1);
            expTimes.add(expAndTimes.get(i + 1));
        }
        int maxLevel = conf.getMaxFeedLevel();
        if (userActivity.getLevel() < maxLevel) {
            int leftCount = 0;
            while (addExp > 0) {
                int currentLevel = userActivity.getLevel();
                FeedLevelConf levelConf = conf.getLevelConf(currentLevel + 1);
                int currentExp = userActivity.getXp();
                if (addExp + currentExp < levelConf.getExp()) {
                    userActivity.setXp(addExp + currentExp);
                    addExp = 0;
                } else {
                    currentLevel++;
                    if (currentLevel == maxLevel) {
                        int leftExp = addExp + currentExp - levelConf.getExp();
                        leftCount = leftExp / conf.getFoodExp(itemGid);
                        rsp.leftReward = new Reward(itemGid, leftCount);
                        addExp = 0;
                    } else {
                        addExp -= (levelConf.getExp() - currentExp);
                    }
                    currentExp = 0;
                    userActivity.setXp(currentExp);
                    userActivity.setLevel(currentLevel);
                    userActivity.markLevelReward(currentLevel, 0);
                    
                    if(userActivity.getUnlockMojoLevel() > 0){
                        userActivity.markUnlockLevelReward(currentLevel, 0);
                    }
                    if (maxLevel == userActivity.getLevel()) {
                        break;
                    }
                }
            }
            if (itemCount >= leftCount) {
                RewardService.getInstance().pay(user, itemGid, itemCount - leftCount);
            } else {
                RewardService.getInstance().giveReward(user, itemGid, leftCount - itemCount);
            }

//            if (rsp.levelUpRewards != null) {
//                RewardService.getInstance().giveRewards(user, rsp.levelUpRewards, true);
//            }

            updateInfo(userActivity);
            rsp.expTimes = expTimes;
            rsp.userActivityDatat = FeedBoxActivityService.instance.queryUserFeedBoxActView(user.getId(), conf.getId());
        } else {

            rsp.randomRewards = conf.getRandomReward(itemGid, itemCount);
            if (rsp.randomRewards != null) {
                RewardService.getInstance().pay(user, itemGid, itemCount);
                RewardService.getInstance().giveRewards(user, rsp.randomRewards, true);
            }
        }
        
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return rsp;
    }

    public RPCUnLockMojoLevelFeedBoxAct.Response unlockMojoLevel(UserInfo user, int mojoLevel, FeedBoxActivityConf conf) {
        RPCUnLockMojoLevelFeedBoxAct.Response rsp = new RPCUnLockMojoLevelFeedBoxAct.Response();
        UserFeedBoxActivity userActivity = findOrCreateInfo(user.getId(), conf.getId());
        Assertion.isTrue(userActivity.getUnlockMojoLevel() == 0 && mojoLevel == 1, "feedbox can not unlock mojo level ,current have unlockMojoLevel", userActivity.getUnlockMojoLevel(), mojoLevel);

        FeedLevelConf levelConf = conf.getLevelConf(mojoLevel);
        RewardService.getInstance().pay(user, new Reward(GlobalType.mojo, levelConf.getGemPrice()));

        int lv = userActivity.getLevel();
//        List<Reward> allRewards = new ArrayList<Reward>();
        for (int i = 1; i <= lv; i++) {
//            FeedLevelConf lConf = conf.getLevelConf(i);
//            allRewards = RewardUtil.combine(allRewards, lConf.getReward2());
        	userActivity.markUnlockLevelReward(i, 0);
        }
//        if (allRewards.size() > 0) {
//            RewardService.getInstance().giveRewards(user, allRewards, true);
//            rsp.rewards = allRewards;
//        }
        if(lv == 0) {
        	userActivity.setUnlockMojoLevel(1);
        }else {
        	userActivity.setUnlockMojoLevel(lv);
		}
        updateInfo(userActivity);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        rsp.userActivityDatat = FeedBoxActivityService.instance.queryUserFeedBoxActView(user.getId(), conf.getId());
        return rsp;
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        return list;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createInfo(UserFeedBoxActivity info) {
        this.storageManager.create(info);
    }

    public void updateInfo(UserFeedBoxActivity info) {
        this.storageManager.update(info);
    }

    public void deleteInfo(UserFeedBoxActivity info) {
        this.storageManager.delete(info);
    }

}
