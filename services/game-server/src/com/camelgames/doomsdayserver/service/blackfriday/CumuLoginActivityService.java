package com.camelgames.doomsdayserver.service.blackfriday;

import java.time.LocalDateTime;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserCumuLoginAct;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

/**
 * @Title: CumuLoginService
 * @ClassName: com.camelgames.doomsdayserver.service.blackfriday.CumuLoginService.java
 * @Description: 黑五累登服务
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-18
 */
public class CumuLoginActivityService {
    public static CumuLoginActivityService instance;

    public CumuLoginActivityService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public UserCumuLoginAct getUserAct(long userId, CumuLoginActivityConf actConf) {
        List<UserCumuLoginAct> acts = storageManager.query(UserCumuLoginAct.class, userId);
        for (UserCumuLoginAct t : acts) {
            if (t.getActivityId() == actConf.getBase().getId()) {
                return t;
            }
        }

        UserCumuLoginAct userAct = new UserCumuLoginAct();
        LocalDateTime now = LocalDateTime.now();
        userAct.setUserId(userId);
        userAct.setEnterTime(Time.nowLong());
        userAct.setActivityId(actConf.getBase().getId());
        if (LocalDateTime.now().isBefore(actConf.getBuyEndDateTime())) {
            userAct.setFreeCumuDays(now.getDayOfYear());
            userAct.setTakeFreeRewardStaus(1);
        }

        userAct.setFreeLoginTime(Time.nowInt());

        storageManager.create(userAct);
        return userAct;
    }

    public void paySuccess(UserCumuLoginAct userAct) {
        userAct.setBuyStatus(GameEnums.BlackFridayBuyState.alreadyBuy.id());

        userAct.setCumuDays(1);
        userAct.setTakePaidRewardStaus(GameEnums.BlackFridayTaskStateEnum.COMPLETE.id());
        userAct.setPaiedLoginTime(Time.nowInt());
        this.storageManager.update(userAct);
        CommonResponse.getMessage(userAct.getUserId()).getUpdate().actTips = ActivityTipService.getTips(userAct.getUserId());
        FourthAnniversaryBpActivityService.instance.recordBpTask(userAct.getUserId(), GameEnums.FourthAnniversaryBpTask.Act3026SignIn);
    }

    /**
     * 玩家上线时调用本方法处理玩家数据
     *
     * @param user
     * @return
     */
    public void processLogin(UserInfo user) {
        CumuLoginActivityConf actConf = CumuLoginActivityManager.instance.getCurrentActivity();
        if (actConf == null) {
            // LoggerService.debug("black friday cumu login act not exists:uid:{}", user.getId());
            return;
        }

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (worldUser != null) {
            if (worldUser.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
                LoggerService.debug("black friday cumu login main city level too little,uid:{}, mian city level:{}", user.getId(), worldUser.getCityLevel() + 1);
                return;
            }
        } else {
            LoggerService.debug("black friday cumu login world user is null,uid:{}, ", user.getId());
            return;
        }

        UserCumuLoginAct userAct = getUserAct(user.getId(), actConf);
        int loginTime = Time.nowInt();
        int nowDayOfYear = Time.dayOfYear(loginTime * 1000L);
        int lastFreeLoginDayOfYear = Time.dayOfYear(userAct.getFreeLoginTime() * 1000L);
        boolean isNeedUpdate = false;

        if (nowDayOfYear != lastFreeLoginDayOfYear) {
            if (LocalDateTime.now().isBefore(actConf.getBuyEndDateTime())) {
                //userAct.setAlertRedPointStatus(1);
                userAct.setTakeFreeRewardStaus(1);
                userAct.setFreeLoginTime(loginTime);
                isNeedUpdate = true;
            }
        }


        if (userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id()) {
            int lastPaidLoginDayOfYear = Time.dayOfYear(userAct.getPaiedLoginTime() * 1000L);
            if (nowDayOfYear != lastPaidLoginDayOfYear && userAct.getTakePaidRewardStaus() == GameEnums.BlackFridayTaskStateEnum.GET_REWARD.id()) {
                //当在配置范围内时
                if (userAct.getCumuDays() + 1 < actConf.getRuleConfMap().size()) {
                    userAct.setCumuDays(userAct.getCumuDays() + 1);
                    userAct.setTakePaidRewardStaus(GameEnums.BlackFridayTaskStateEnum.COMPLETE.id());
                    userAct.setPaiedLoginTime(loginTime);
                    isNeedUpdate = true;
                }
            }
        }
        if (isNeedUpdate) {
            this.storageManager.update(userAct);
        }
    }

    public List<Reward> takeFreeRwd(UserInfo user, UserCumuLoginAct userAct, CumuLoginActivityConf actConf) {
        LocalDateTime now = LocalDateTime.now();
        Assertion.isTrue(now.isBefore(actConf.getBuyEndDateTime()), RPCErrorType.ErrorDataError, "black friday cumu login uid :%d,free reward is out of date," +
                "canot take, limit date time:%s, cur date time:%s", user.getId(), actConf.getBuyEndDateTime(), now);
        userAct.setTakeFreeRewardStaus(2);
        userAct.setFreeLoginTime(Time.nowInt());

        RewardService.getInstance().giveRewards(user, actConf.getFreeRewards());

        this.storageManager.update(userAct);

        addGetRewardComLog(user.getId(), Time.nowInt(), 0);

        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());
        return actConf.getFreeRewards();
    }


    public List<Reward> takePaidRwd(UserInfo user, UserCumuLoginAct userAct, CumuLoginActivityConf actConf) {
        userAct.setTakePaidRewardStaus(2);
        userAct.setPaiedLoginTime(Time.nowInt());
        List<Reward> rwds = actConf.getRuleConfMap().get(userAct.getCumuDays()).getRewards();
        RewardService.getInstance().giveRewards(user, rwds);

        this.storageManager.update(userAct);

        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());

        addGetRewardComLog(user.getId(), 0, userAct.getCumuDays());
        return rwds;
    }

    public void addGetRewardComLog(long userId, int timeInt, int day) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(timeInt), String.valueOf(day));
            log.setLogName("black_friday_cumu_login");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("black_friday_cumu_login log error!");
        }
    }

    /****************************************************************************************以下部分为测试方法**************************************************/
    public void testClearUserDataByUid(long userId) {
        CumuLoginActivityConf actConf = CumuLoginActivityManager.instance.getCurrentActivity();
        UserCumuLoginAct userAct = this.getUserAct(userId, actConf);
        this.storageManager.delete(userAct);
    }

}
