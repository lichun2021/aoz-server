package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameEnums.TipShape;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.user.UserHeroLotteryActivity;
import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroLotteryItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.HeroLotteryActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HeroLotteryActivityService {

    public static HeroLotteryActivityService instance;
    private GameStorageManager storageManager;

    public HeroLotteryActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserHeroLotteryActivity userHeroLotteryActivity) {
        this.storageManager.create(userHeroLotteryActivity);
    }

    public void delete(UserHeroLotteryActivity userHeroLotteryActivity) {
        this.storageManager.delete(userHeroLotteryActivity);
    }

    public void update(UserHeroLotteryActivity userHeroLotteryActivity) {
        this.storageManager.update(userHeroLotteryActivity);
    }

    public UserHeroLotteryActivity getUserHeroLotteryActivity(long userId, long activityId) {
        List<UserHeroLotteryActivity> objects = this.storageManager.query(UserHeroLotteryActivity.class, userId);
        return objects.stream().filter(o -> o.getActivityId() == activityId).findFirst().orElse(null);
    }

    public UserHeroLotteryActivity getOrCreateUserHeroLotteryActivity(long userId, long activityId) {
        UserHeroLotteryActivity userAct = getUserHeroLotteryActivity(userId, activityId);
        if (userAct == null) {
            userAct = new UserHeroLotteryActivity();
            userAct.setUserId(userId);
            userAct.setActivityId(activityId);
            create(userAct);
        }
        if (!Time.isSameDay(userAct.getDailyResetTime(), Time.nowLong())) {
            userAct.setCoinDay(userAct.getCoinDay() + 1);
            userAct.setDailyResetTime(Time.nowLong());
            update(userAct);
            HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getConfById(activityId);
            if (activityConf != null) {
                int coinCount = activityConf.getDailyFreeTimes(userAct.getCoinDay());
                if (coinCount > 0) {
                    userAct.setFreeCoin(userAct.getFreeCoin() + coinCount);
                    update(userAct);
                }
            }
        }
        return userAct;
    }

    public void processLogin(UserInfo user) {

    }

    public void onBootstrap() {

    }

    public List<ViewHeroLotteryItem> lottery(HeroLotteryActivityConf activityConf, int num, UserHeroLotteryActivity userLottery) {
        long userId = userLottery.getUserId();
        List<ViewHeroLotteryItem> viewRewards = Lists.newArrayList();
        int weight1Num = Math.min(num, Math.max(userLottery.getCount() + num - activityConf.getWeight1Times(), 0));
        int weightNum = weight1Num > 0 ? num - weight1Num : num;
        for (int i = 0; i < weightNum; i++) {
            Integer id = activityConf.getPool0().get();
            HeroLotteryActivityConf.ItemConf itemConf = activityConf.getItemConf(id);
            Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d activity id %d hero lottery pool-0 item id %d error.", userId, id);
            viewRewards.add(itemConf.toView());
        }
        for (int i = 0; i < weight1Num; i++) {
            Integer id = activityConf.getPool1().get();
            HeroLotteryActivityConf.ItemConf itemConf = activityConf.getItemConf(id);
            Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d activity id %d hero lottery pool-1 item id %d error.", userId, id);
            viewRewards.add(itemConf.toView());
        }
        return viewRewards;
    }

    public int currentStage(UserHeroLotteryActivity userHeroLotteryActivity, HeroLotteryActivityConf activityConf) {
        List<Integer> stageList = Lists.newArrayList(activityConf.getBox().keySet()).stream().sorted().collect(Collectors.toList());
        for (Integer stage : stageList) {
            if (userHeroLotteryActivity != null && userHeroLotteryActivity.getCount() < stage) {
                return stage;
            }
        }
        return Collections.max(stageList);
    }

    public List<ViewStageReward> stageRewards(UserHeroLotteryActivity userHeroLotteryActivity, HeroLotteryActivityConf activityConf) {
        List<ViewStageReward> viewStageRewards = Lists.newArrayList();
        activityConf.getBox().forEach((count, rewards) -> {
            ViewStageReward view = new ViewStageReward();
            view.stageId = count;
            view.rewards = rewards;
            view.state = RewardStatus.locked.id();
            if (userHeroLotteryActivity == null) {
                return;
            }
            if (userHeroLotteryActivity.getStages().contains(count)) {
                view.state = RewardStatus.received.id();
            } else if (userHeroLotteryActivity.getCount() >= count) {
                view.state = RewardStatus.notReceived.id();
            }
            viewStageRewards.add(view);
        });
        return viewStageRewards;
    }

    public boolean tips(UserInfo user) {
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        if (activityConf == null || !activityConf.isLevelValid(user.getId())) {
            return false;
        }
        UserHeroLotteryActivity userLottery = getUserHeroLotteryActivity(user.getId(), activityConf.id());
        if (userLottery == null) {
            return false;
        }
        return stageRewardTip(userLottery, activityConf);
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        if (activityConf == null || !activityConf.isLevelValid(user.getId())) {
            return tips;
        }
        UserHeroLotteryActivity userLottery = getOrCreateUserHeroLotteryActivity(user.getId(), activityConf.id());
        if (userLottery == null) {
            return tips;
        }
        if (stageRewardTip(userLottery, activityConf) || coinTip(userLottery, activityConf)) {
            return Arrays.asList(activityConf.id(), (long) TipShape.box.id());
        }
        return tips;
    }

    public List<Long> getTips2(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        if (activityConf == null || !activityConf.isLevelValid(user.getId())) {
            return tips;
        }
        UserHeroLotteryActivity userLottery = getUserHeroLotteryActivity(user.getId(), activityConf.id());
        if (userLottery == null) {
            return tips;
        }
        if (stageRewardTip(userLottery, activityConf)) {
            return Arrays.asList(activityConf.id(), (long) TipShape.box.id());
        }
        if (coinTip(userLottery, activityConf)) {
            return Arrays.asList(activityConf.id(), (long) TipShape.box.id());
        }
        return tips;
    }

    public boolean stageRewardTip(UserHeroLotteryActivity userLottery, HeroLotteryActivityConf activityConf) {
        for (Integer stageId : activityConf.getBox().keySet()) {
            if (userLottery.getCount() >= stageId && !userLottery.getStages().contains(stageId)) {
                return true;
            }
        }
        return false;
    }

    private boolean coinTip(UserHeroLotteryActivity userLottery, HeroLotteryActivityConf activityConf) {
        return userLottery.getFreeCoin() + userLottery.getCoin() > 0;
    }

    public void checkCoin(HeroLotteryActivityConf activityConf) {
        if (activityConf == null) {
            return;
        }
        ActivityState status = ActivityService.instance.getOrCreateActivityState(activityConf.id(), activityConf.getBase());
        if (status.getValue1() > 0) {
            return;
        }
        status.setValue1(Time.nowInt());
        ActivityService.instance.update(status);
        String sql = "SELECT * FROM " + UserHeroLotteryActivity.EntryTableName + " WHERE (activity_id = ? AND coin > ?) OR (activity_id = ? AND `count` > ?)";
        Object[] params = {activityConf.id(), 0, activityConf.id(), Collections.min(activityConf.getBox().keySet())};
        List<UserHeroLotteryActivity> userLotteryList = this.storageManager.getDbTool().queryList(sql, UserHeroLotteryActivity.class, params);
        for (UserHeroLotteryActivity userLottery : userLotteryList) {
            long userId = userLottery.getUserId();
            // int coin = userLottery.getCoin() + userLottery.getFreeCoin();
            int coin = userLottery.getCoin();
            log(MailType.HeroLotteryReward.name(), userId, activityConf.id(), userLottery.getCoin(), userLottery.getFreeCoin(), null);
            if (coin <= 0) {
                continue;
            }
            List<ViewHeroLotteryItem> items = lottery(activityConf, coin, userLottery);
            userLottery.setCoin(0);
            // userLottery.setFreeCoin(0);
            userLottery.setCount(userLottery.getCount() + coin);
            update(userLottery);
            List<Reward> rewards = items.stream().map(view -> view.reward).collect(Collectors.toList());
            if (rewards.isEmpty()) {
                continue;
            }
            Mails.sendHeroLotteryRewardMail(MailType.HeroLotteryReward, userId, activityConf, "5", "6", RewardUtil.combine(rewards), coin);
        }
        for (UserHeroLotteryActivity userLottery : userLotteryList) {
            long userId = userLottery.getUserId();
            List<Reward> rewards = Lists.newArrayList();
            List<Integer> ids = Lists.newArrayList();
            for (Map.Entry<Integer, List<Reward>> conf : activityConf.getBox().entrySet()) {
                if (userLottery.getStages().contains(conf.getKey()) || userLottery.getCount() < conf.getKey()) {
                    continue;
                }
                ids.add(conf.getKey());
                rewards = RewardUtil.combine(rewards, conf.getValue());
            }
            log(MailType.HeroLotteryStageReward.name(), userId, activityConf.id(), userLottery.getCoin() + userLottery.getFreeCoin(), userLottery.getCount(), ids);
            if (rewards.isEmpty()) {
                continue;
            }
            Mails.sendHeroLotteryRewardMail(MailType.HeroLotteryStageReward, userId, activityConf, "3", "4", rewards, 0);
        }
    }

    public void testMail(long userId, HeroLotteryActivityConf activityConf) {
        if (activityConf == null) {
            return;
        }
        UserHeroLotteryActivity userLottery = getUserHeroLotteryActivity(userId, activityConf.id());
        int coin = userLottery.getCoin();
        if (coin > 0) {
            List<ViewHeroLotteryItem> items = lottery(activityConf, coin, userLottery);
            List<Reward> rewards1 = items.stream().map(view -> view.reward).collect(Collectors.toList());
            if (!rewards1.isEmpty()) {
                Mails.sendHeroLotteryRewardMail(MailType.HeroLotteryReward, userId, activityConf, "5", "6", RewardUtil.combine(rewards1), coin);
            }
        }

        int count = userLottery.getCount() + coin;
        List<Reward> rewards2 = Lists.newArrayList();
        List<Integer> ids = Lists.newArrayList();
        for (Map.Entry<Integer, List<Reward>> conf : activityConf.getBox().entrySet()) {
            if (userLottery.getStages().contains(conf.getKey()) || count < conf.getKey()) {
                continue;
            }
            ids.add(conf.getKey());
            rewards2 = RewardUtil.combine(rewards2, conf.getValue());
        }
        if (!rewards2.isEmpty()) {
            Mails.sendHeroLotteryRewardMail(MailType.HeroLotteryStageReward, userId, activityConf, "3", "4", rewards2, 0);
        }
    }

    private void log(String name, long userId, long activityId, int val1, int val2, List<Integer> val3) {
        try {
            String v3 = val3 == null ? "" : GameUtility.convertListToString(val3);
            RewardLog log = new RewardLog(0, val1, val2, activityId + "", v3);
            log.setLogName(name);
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add log name {} user {} actId {} val1 {} val2 {} val3 {}.", name, userId, activityId, val1, val2, val3 == null ? "" : GameUtility.convertListToString(val3));
        }
    }

    public Integer getCoinCount(UserInfo user) {
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        Integer count = null;
        if (activityConf == null) {
            return count;
        }
        UserHeroLotteryActivity userHeroLotteryActivity = getOrCreateUserHeroLotteryActivity(user.getId(), activityConf.id());
        if (userHeroLotteryActivity == null) {
            return count;
        }
        return userHeroLotteryActivity.getCoin() + userHeroLotteryActivity.getFreeCoin();
    }
}
