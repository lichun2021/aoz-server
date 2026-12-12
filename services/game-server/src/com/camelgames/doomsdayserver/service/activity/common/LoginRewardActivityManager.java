package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LoginRewardActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserLoginRewardActivity;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class LoginRewardActivityManager extends CommonActivityManager {
    public static LoginRewardActivityManager instance;

    public LoginRewardActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.loginReward;
    }

    public LoginRewardActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (LoginRewardActivityConf) conf;
            }
        }
        return null;
    }

    public List<Reward> getReward(LoginRewardActivityConf conf, UserInfo user) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        List<Reward> rewards = new ArrayList<Reward>();
        try {
            if (conf != null && conf.timeIsInActivity(Time.nowInt())) {
                rewards.addAll(conf.getRewards(cityLevel));
            }
        } catch (Exception e) {
            LoggerService.error("LoginRewardActivityManager。getReward error. level:" + cityLevel, e);
        }

        rewards = RewardUtil.combine(rewards);
        LoggerService.debug("LoginRewardActivityManager。getReward  level:" + cityLevel + " reward:" + (rewards.size() > 0 ? rewards.get(0).getId() + ":" + rewards.get(0).getCount() : 0));
        return rewards;
    }

    public boolean canGetReward(LoginRewardActivityConf conf, UserInfo user) {
        if (conf != null && conf.timeIsInActivity(Time.nowInt())) {
            List<Reward> rewards = getReward(conf, user);
            if (rewards.size() > 0) {
                UserLoginRewardActivity upa = ActivityService.instance.getUserActivityByActivityId(UserLoginRewardActivity.class, user.getId(), conf.getBase().getId());
                if (upa == null) {
                    upa = new UserLoginRewardActivity();
                    upa.setActivityId(conf.getBase().getId());
                    upa.setUserId(user.getId());
                    upa.setRewardTime(0);
                    ActivityService.instance.create(upa);
                    return true;
                } else {
                    return upa.canGetReward(Time.nowInt());
                }
            }
        }
        return false;
    }

    public List<Reward> userGetReward(LoginRewardActivityConf conf, UserInfo user) {
        List<Reward> rewards = new ArrayList<Reward>();
        int now = Time.nowInt();
        if (conf != null && conf.timeIsInActivity(now)) {
            rewards = getReward(conf, user);
            if (rewards.size() > 0) {
                UserLoginRewardActivity upa = ActivityService.instance.getUserActivityByActivityId(UserLoginRewardActivity.class, user.getId(), conf.getBase().getId());

                if (upa == null) {
                    upa = new UserLoginRewardActivity();
                    upa.setActivityId(conf.getBase().getId());
                    upa.setUserId(user.getId());
                    upa.setRewardTime(0);
                    ActivityService.instance.create(upa);
                }

                if (upa.canGetReward(now)) {
                    upa.setRewardTime(now);
                    ActivityService.instance.update(upa);
                    RewardService.getInstance().giveRewards(user, rewards);
                    LoggerService.debug("get login reward actid=" + conf.getBase().getId() + " user=" + user.getId());
                    CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
                }
            }
        }
        return rewards;
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        LoginRewardActivityConf conf = getCurrentActConf();
        if (conf == null) {
            return tips;
        }
        if (canGetReward(conf, user)) {
            tips.add(conf.id());
            tips.add(1L);
        }
        return tips;
    }
}
