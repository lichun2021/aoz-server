package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf.MainCityBPReward;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMainCityBP;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMainCityBPReward;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

public class MainCityBPActivityService {
    public static MainCityBPActivityService instance;
    private GameStorageManager storageManager;

    public MainCityBPActivityService() {
        instance = this;
    }

    public void createNewUser(UserInfo user) {
        MainCityBPActivityConf conf = MainCityBPActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            return;
        }
        UserMainCityBPActInfo info = this.findActInfo(user.getId());
        if (info == null) {
            info = new UserMainCityBPActInfo();
            info.setActivityId(conf.getBase().getId());
            info.setUserId(user.getId());
            info.setEnterTime(user.getCreateTime() * Time.Second);
            this.create(info);
        }
    }

    public void processLogin(UserInfo user) {
        MainCityBPActivityConf conf = MainCityBPActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            return;
        }
        UserMainCityBPActInfo info = findActInfo(user.getId());
        if (info == null) {
            return;
        }
        if (info.getSettleTime() > 0) {
            return;
        }
        long endTime = info.getEnterTime() + conf.getDuration() * Time.Day;
        if (Time.nowLong() >= endTime) {
            settle(user, conf, info);
        }
    }

    private void settle(UserInfo user, MainCityBPActivityConf conf, UserMainCityBPActInfo info) {
        int cityLevel = CityService.instance.getCityLevel(user.getId()) + 1;
        List<Reward> rewards = Lists.newArrayList();
        if (cityLevel > info.getNormalRewardLevel()) {
            for (int i = info.getNormalRewardLevel() + 1; i <= cityLevel; i++) {
                if (i > conf.getRewards().size()) {
                    break;
                }
                MainCityBPReward rewardConf = conf.getRewards().get(i);
                rewards = RewardUtil.combine(rewards, rewardConf.getNormalRewards());
            }
            info.setNormalRewardLevel(Math.min(cityLevel, conf.getRewards().size()));
        }
        if (info.isPaid() && cityLevel > info.getPaidRewardLevel()) {
            for (int i = info.getPaidRewardLevel() + 1; i <= cityLevel; i++) {
                if (i > conf.getRewards().size()) {
                    break;
                }
                MainCityBPReward rewardConf = conf.getRewards().get(i);
                rewards = RewardUtil.combine(rewards, rewardConf.getPayRewards());
            }
            info.setPaidRewardLevel(Math.min(cityLevel, conf.getRewards().size()));
        }
        if (rewards.size() > 0) {
            long activityId = conf.getBase().getId();
            WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
            String title = conf.getBase().getContent3("1", wu.getLanguage());
            String content = conf.getBase().getContent3("3", wu.getLanguage());
            Mails.sendMainCityBPMail(user.getId(), activityId, rewards, title, content);
        }
        info.setSettleTime(Time.nowInt());
        this.update(info);
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public List<UserMainCityBPActInfo> findActInfos(long userId) {
        return this.storageManager.query(UserMainCityBPActInfo.class, userId);
    }

    public UserMainCityBPActInfo findActInfo(long userId) {
        List<UserMainCityBPActInfo> lst = findActInfos(userId);
        if (lst.size() == 0) {
            return null;
        }
        return lst.get(0);
    }

    public void create(UserMainCityBPActInfo info) {
        this.storageManager.create(info);
    }

    public void update(UserMainCityBPActInfo info) {
        this.storageManager.update(info);
    }

    public List<ViewMainCityBP> toView(UserMainCityBPActInfo info) {
        int cityLevel = CityService.instance.getCityLevel(info.getUserId()) + 1;
        List<ViewMainCityBP> views = Lists.newArrayList();
        MainCityBPActivityConf conf = MainCityBPActivityManager.instance.getCurrentActivityConf();
        Map<Integer, MainCityBPReward> rewards = conf.getRewards();
        int size = rewards.size();
        for (int i = 1; i <= size; i++) {
            MainCityBPReward reward = rewards.get(i);
            ViewMainCityBP view = new ViewMainCityBP();
            view.level = i;
            ViewMainCityBPReward normalRewards = new ViewMainCityBPReward();
            normalRewards.rewards = reward.getNormalRewards();
            normalRewards.status = cityLevel < i ? RewardStatus.locked.id() :
                    (info.getNormalRewardLevel() < i ? RewardStatus.notReceived.id() : RewardStatus.received.id());
            normalRewards.special = reward.isNormalSpecial();
            view.normalRewards = normalRewards;
            ViewMainCityBPReward paidRewards = new ViewMainCityBPReward();
            paidRewards.rewards = reward.getPayRewards();
            paidRewards.status = !info.isPaid() ? RewardStatus.locked.id() :
                    (cityLevel < i ? RewardStatus.locked.id() : (info.getPaidRewardLevel() < i ?
                            RewardStatus.notReceived.id() : RewardStatus.received.id()));
            paidRewards.special = reward.isPaySpecial();
            view.paidRewards = paidRewards;
            views.add(view);
        }
        return views;
    }

}
