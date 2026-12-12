package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.LabaActivityData;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserLabaActivityData;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.LabaActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.LabaActivityConf.LabaConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaPlayDada;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaTopUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaUserData;
import com.camelgames.doomsdayserver.service.LabaService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;

public class LabaActivityManager extends CommonActivityManager implements ActivityItemInterface {
    public static LabaActivityManager instance;
    Random random = new Random();
    private int[][] rewardCountMap = new int[][] { { 1, 3 }, { 2, 4 }, { 5, 5 } };
    private List<ViewLabaTopUser> topusers = null;
    private static int gemAwardCount = 0;

    public LabaActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.Laba;
    }

    @Override
    public void checkStatus() {
        super.checkStatus();
        initTopUser();
    }


    public void initTopUser() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                LabaActivityConf labaconf = (LabaActivityConf) conf;
                LabaService.instance.initLabaActivity(labaconf.getId(), labaconf.getInitMojo());
                List<UserLabaActivityData> topList = LabaService.instance.getlastMojoRewardUser(conf.getBase().getId());
                List<ViewLabaTopUser> tus = new ArrayList<ViewLabaTopUser>();
                for (UserLabaActivityData data : topList) {
                    if (WorldUserManager.getInstance().isLocalUser(data.getUserId())) {
                        ViewUserSimple us = ViewService.instance.createSimplestUserInfoView(data.getUserId());
                        if (us == null) {
                            continue;
                        }
                        ViewLabaTopUser tuser = new ViewLabaTopUser();
                        tuser.user = us;
                        tuser.time = data.getRewardTime();
                        tuser.count = data.getRewrdCount() * data.getRate();
                        tus.add(tuser);
                    }
                }
                topusers = tus;
            }

        }
    }

    public void refreshTopUserCatch(ViewLabaTopUser tuser) {
        List<ViewLabaTopUser> tusers = new ArrayList<ViewLabaTopUser>();
        tusers.add(tuser);
        if (topusers == null) {
            initTopUser();
        }
        for (int i = 0; i < topusers.size() && tusers.size() < 3; i++) {
            ViewLabaTopUser user = topusers.get(i);
            if (!user.user.id.equals(tuser.user.id)) {
                tusers.add(user);
            }
        }
        topusers = tusers;
    }

    public LabaActivityConf getActivity(long activityId) {
        return (LabaActivityConf) activityConfMap.get(activityId);
    }

    public int getShowCountByRewardCount(int rewardCount) {
        if (rewardCount == 0) {
            int showCount = 0;
            showCount = random.nextInt(4);
            return (showCount < 3) ? 1 : 2;
        }
        for (int i = 0; i < this.rewardCountMap.length; i++) {
            if (rewardCount == this.rewardCountMap[i][0]) {
                return rewardCountMap[i][1];
            }
        }
        return 1;
    }

    public synchronized ViewLabaPlayDada getRandomReward(long activityId) {
        LabaActivityConf activityConf = getActivity(activityId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "user laba activity is finished");

        int toalWeight = 0;
        LabaActivityData labaActivity = LabaService.instance.getLabaActivity(activityConf.getId());
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "laba activity data is null");

        int historys = labaActivity.getHistroyReward();
        List<LabaConf> confList = activityConf.getLabaList();
        int[] weights = new int[confList.size()];
        for (int i = 0; i < confList.size(); i++) {
            LabaConf conf = confList.get(i);
            int weight = conf.getWeight();
            if (gemAwardCount != historys && conf.getGid() == GlobalType.labaGemAward.getId()) {
                LoggerService.debug("laba get randomReward gem award stat count not match old=" + gemAwardCount + " new=" + historys);
                weight = 0;
            } else if (conf.getGid() == GlobalType.labaGemAward.getId() && (historys + 1) > activityConf.getWeightAdd()[0]) {
                weight = weight + ((historys + 1) - activityConf.getWeightAdd()[0]) * activityConf.getWeightAdd()[1];
            }
            toalWeight = toalWeight + weight;
            weights[i] = weight;
        }
        int pr = random.nextInt(toalWeight);
        LabaConf conf = null;
        int value = 0;
        for (int i = 0; i < weights.length; i++) {
            value = value + weights[i];
            if (pr < value) {
                conf = confList.get(i);
                break;
            }
        }

        ViewLabaPlayDada labaReward = new ViewLabaPlayDada();
        if (conf != null) {
            int count = conf.getRandomCount();
            if (count > 0) {
                labaReward.reward = new Reward(conf.getGid(), conf.getLevel(), conf.getCount());
                labaReward.count = count;
                labaReward.rewardId = conf.getId();
            }
            if (labaReward.reward != null && labaReward.reward.getId() == GlobalType.labaGemAward.getId()) {
                gemAwardCount = 0;
            } else {
                gemAwardCount = historys + 1;
            }
        }
        return labaReward;
    }

    public ViewLabaUserData getLabaUserDataView(long userId, long activityId, boolean isFreshHistoryList) {
        LabaActivityConf activityConf = getActivity(activityId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "user laba activity is finished");

        LabaActivityData labaActivity = LabaService.instance.getLabaActivity(activityConf.getId());
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "laba activity data is null");

        UserLabaActivityData actData = LabaService.instance.getUserLabaActivityData(userId, activityId);
        Assertion.notNull(actData, RPCErrorType.ErrorDataError, "act data is null. userId %d, activityId %d", userId, activityId);
        ViewLabaUserData labaData = new ViewLabaUserData();
        labaData.leftCount = activityConf.getDayPlayMaxCount() - actData.getDayCount();
        labaData.totalMojo = labaActivity.getMojo();
        labaData.maxReward = new Reward(GlobalType.freeMojo.getId(), 0, (int) (labaData.totalMojo * (activityConf.getGemRewardRate() / 100.0)));
        labaData.maxRewardCount = rewardCountMap[2][0];
        List<Integer> viewRewardIdList = new ArrayList<Integer>();
        boolean isShuffle = true;
        if (actData.getLastReward() != null && actData.getLastReward().size() > 0) {
            for (Integer value : actData.getLastReward()) {
                LabaConf labaConf = activityConf.getLabaConf(value);
                if (labaConf != null) {
                    viewRewardIdList.add(value);
                }
            }
            isShuffle = false;
        }
        viewRewardIdList = getViewRewardList(activityId, viewRewardIdList);
        if (isShuffle) {
            Collections.shuffle(viewRewardIdList);
        }
        labaData.viewRewards = parseRewardIdToRewardList(activityId, viewRewardIdList);
        if (isFreshHistoryList) {
            if (topusers == null) {
                initTopUser();
            }
            labaData.history = new ArrayList<ViewLabaTopUser>();
            labaData.history.addAll(this.topusers);
        }
        return labaData;

    }

    public List<Reward> parseRewardIdToRewardList(long activityId, List<Integer> rewardIdList) {
        LabaActivityConf activityConf = getActivity(activityId);
        List<Reward> rewardList = new ArrayList<Reward>();
        for (Integer rewardId : rewardIdList) {
            LabaConf conf = activityConf.getLabaConf(rewardId);
            rewardList.add(conf.getReward());
        }
        return rewardList;
    }

    public List<Integer> getViewRewardList(long activityId, List<Integer> oldRewardList) {

        LabaActivityConf activityConf = getActivity(activityId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "user laba activity is finished");
        LabaActivityData labaActivity = LabaService.instance.getLabaActivity(activityConf.getId());
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "laba activity data is null");
        if (oldRewardList == null) {
            oldRewardList = new ArrayList<Integer>();
        }
        List<LabaConf> confList = activityConf.getLabaList();
        List<LabaConf> list = new ArrayList<LabaConf>();
        list.addAll(confList);
        while (oldRewardList.size() < LabaActivityConf.max_reward_count) {
            int ind = new Random().nextInt(list.size());
            LabaConf newConf = list.get(ind);
            list.remove(ind);
            if (!oldRewardList.contains(newConf.getId())) {
                int showCount = getShowCountByRewardCount(0);
                for (int i = 0; i < showCount && oldRewardList.size() < LabaActivityConf.max_reward_count; i++) {
                    oldRewardList.add(newConf.getId());
                }
            }
        }
        return oldRewardList;
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        boolean isExpiredTime = false;
        for (CommonActivityConf aconf : this.activityList) {
            LabaActivityConf conf = (LabaActivityConf) aconf;
            if (conf.getGid() == itemGid) {
                if (!conf.isFinished()) {
                    return false;
                } else {
                    isExpiredTime = true;
                }

            }
        }

        return isExpiredTime;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (!GlobalType.isActivityItem(gid)) {
            return ViewItemExtra.of(GameEnums.ItemViewType.None);
        }
        for (CommonActivityConf aconf : this.activityList) {
            LabaActivityConf conf = (LabaActivityConf) aconf;
            if (conf.isStarted() && !conf.isFinished() && conf.getGid() == gid) {
                return ViewItemExtra.of(ItemViewType.Laba, conf.getId(), conf.getBase().getEndTime());
            }
        }
        return ViewItemExtra.of(ItemViewType.unknownItem);
    }

}