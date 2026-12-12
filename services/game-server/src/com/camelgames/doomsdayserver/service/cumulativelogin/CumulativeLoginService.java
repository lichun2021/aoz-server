package com.camelgames.doomsdayserver.service.cumulativelogin;

import java.util.Iterator;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.CumulativeLoginActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCumulativeLoginActivity;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * @ClassName CumulativeLoginService
 * @BelongPackage com.camelgames.doomsdayserver.service.cumulativelogin
 * @Description: 连续登录业务类
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/6/29
 * @Version V1.1.0
 */
public class CumulativeLoginService {

    public static CumulativeLoginService instance;
    private GameStorageManager storageManager;

    public CumulativeLoginService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    /**
     * 本服逻辑根据用户Id和活动Id获取,获取数据内容的这个使用此方法
     *
     * @param userId
     * @param activityId
     * @return
     */
    public UserCumulativeLoginActivity getUserCumulativeLoginActivity(long userId, long activityId) {
        List<UserCumulativeLoginActivity> list = storageManager.query(UserCumulativeLoginActivity.class, userId);
        for (UserCumulativeLoginActivity userCumulativeLoginActivity : list) {
            if (userCumulativeLoginActivity.getActivityId() == activityId) {
                return userCumulativeLoginActivity;
            }
        }
        return null;
    }

    /**
     * 仅用于迁移账号时才用此方法，其他地方不建议使用
     *
     * @param userId
     * @return
     */
    public UserCumulativeLoginActivity getUserCumulativeLoginActivityByUid(long userId) {
        List<UserCumulativeLoginActivity> list = storageManager.query(UserCumulativeLoginActivity.class, userId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;

    }



    /**
     * 玩家上线时调用本方法处理玩家数据
     *
     * @param userId
     * @return
     */
    public UserCumulativeLoginActivity processLogin(long userId, int loginTime, CumulativeLoginActivityConf actConf) {
        UserCumulativeLoginActivity userCumulativeLoginActivity = getUserCumulativeLoginActivity(userId, actConf.getId());
        if (userCumulativeLoginActivity == null) {
            userCumulativeLoginActivity = new UserCumulativeLoginActivity();
            userCumulativeLoginActivity.setUserId(userId);
            userCumulativeLoginActivity.setCumulativeDays(1);
            userCumulativeLoginActivity.setEnterTime(loginTime);
            userCumulativeLoginActivity.setLoginTime(loginTime);
            userCumulativeLoginActivity.setActivityId(actConf.getId());
            userCumulativeLoginActivity.setRewardState(Boolean.TRUE);
            create(userCumulativeLoginActivity);
            return userCumulativeLoginActivity;
        } else {
            int dayOfYear = Time.dayOfYear(loginTime * 1000L);
            int lastLoginDayOfYear = Time.dayOfYear(userCumulativeLoginActivity.getLoginTime() * 1000L);
            if (!userCumulativeLoginActivity.getRewardState() && dayOfYear != lastLoginDayOfYear
                    && userCumulativeLoginActivity.getCumulativeDays() < actConf.getRuleConfMap().values().size()) {
                userCumulativeLoginActivity.setRewardState(Boolean.TRUE);
                userCumulativeLoginActivity.setLoginTime(loginTime);
                userCumulativeLoginActivity.setCumulativeDays(userCumulativeLoginActivity.getCumulativeDays() + 1);
                update(userCumulativeLoginActivity);
                return userCumulativeLoginActivity;
            }
        }
        return userCumulativeLoginActivity;
    }

    /**
     * 领取新登录的奖励
     *
     * @param userInfo
     * @param conf
     * @return
     */
    public List<Reward> takeReward(UserInfo userInfo, CumulativeLoginActivityConf conf) {
        UserCumulativeLoginActivity userCumulativeLoginActivity = getUserCumulativeLoginActivity(userInfo.getId(), conf.getId());

        Assertion.notNull(userCumulativeLoginActivity, RPCErrorType.ErrorDataError, "user %d have no data,error", userInfo.getId());
        Assertion.isTrue(userCumulativeLoginActivity.getRewardState(), RPCErrorType.ErrorDataError, "user %d cannot get cumulative login reward,error",
                userInfo.getId());

        List<Reward> rewards = conf.getRuleConfMap().get(userCumulativeLoginActivity.getCumulativeDays()).getRewards();
        //对结果集进行必要处理，如果有英雄需要转换为奖励碎片
        List<Reward> newRewards = Lists.newArrayList();
        newRewards.addAll(rewards);
        Iterator<Reward> it = newRewards.iterator();
        List<Reward> replaceRewards = Lists.newArrayList();
        while(it.hasNext()) {
            Reward r = it.next();
            if (ConfigManager.getInstance().getHeroConfMap().containsKey(r.getId()) && HeroService.instance.getUserHero(userInfo.getId(), r.getId()) != null) {
                it.remove();
                replaceRewards.add(HeroConfManager.instance.getReturnPiece(r.getId(), r.getCount()));
            }
        }
        if(replaceRewards.size() > 0){
            newRewards.addAll(replaceRewards);
            newRewards = Reward.getCombineRewards(newRewards);
        }
        RewardService.getInstance().giveRewards(userInfo, rewards);

        userCumulativeLoginActivity.setLoginTime(Time.nowInt());
        userCumulativeLoginActivity.setRewardState(Boolean.FALSE);

        update(userCumulativeLoginActivity);

        CommonResponse.getUpdate(userInfo.getId()).actTips = ActivityTipService.getTips(userInfo.getId());
        return newRewards;
    }

    public boolean create(UserCumulativeLoginActivity userCumulativeLoginActivity) {
        return storageManager.create(userCumulativeLoginActivity);
    }


    public boolean update(UserCumulativeLoginActivity userCumulativeLoginActivity){
        return storageManager.update(userCumulativeLoginActivity);
    }


}
