package com.camelgames.doomsdayserver.service.actcollectionfornewuser;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActCollectionType;
import com.camelgames.doomsdayserver.GameEnums.BlackFridayTaskStateEnum;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionActivityConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.ActCollectionActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class AcCumuLoginActivityService {
    public static AcCumuLoginActivityService instance;

    public AcCumuLoginActivityService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }
    public UserAcCumuLoginAct getUserAct(long userId, AcCumuLoginActivityConf actConf) {
        List<UserAcCumuLoginAct> acts = storageManager.query(UserAcCumuLoginAct.class, userId);
        for (UserAcCumuLoginAct t : acts) {
            if (t.getActivityId() == actConf.getBase().getId()) {
                return t;
            }
        }
        return null;
    }

    public List<UserAcCumuLoginAct> getUserActs(long userId) {
        return storageManager.query(UserAcCumuLoginAct.class, userId);
    }

    public UserAcCumuLoginAct getUserActByUserId(long userId) {
        List<UserAcCumuLoginAct> acts = storageManager.query(UserAcCumuLoginAct.class, userId);
        for (UserAcCumuLoginAct t : acts) {
            return t;
        }
        return null;
    }

    public UserAcCumuLoginAct getOrCreateUserAct(long userId, AcCumuLoginActivityConf actConf) {
        List<UserAcCumuLoginAct> acts = storageManager.query(UserAcCumuLoginAct.class, userId);
        for (UserAcCumuLoginAct t : acts) {
            if (t.getActivityId() == actConf.getBase().getId()) {
                return t;
            }
        }

        UserAcCumuLoginAct userAct = new UserAcCumuLoginAct();
        int now = Time.nowInt();
        userAct.setUserId(userId);
        userAct.setEnterTime(Time.nowLong());
        userAct.setActivityId(actConf.getBase().getId());


        userAct.setFreeLoginTime(now);

        userAct.setStart(now);
        userAct.setEnd(userAct.getStart()+ actConf.getDurationSecs());
        userAct.setTakrFreeEnd(userAct.getStart()+ actConf.getCanTakeFreeDurationSecs());
        userAct.setCanBuyEnd(userAct.getStart()+actConf.getCanBuyDurationSecs());
        userAct.setCanTakePaidRwsEnd(userAct.getStart() + actConf.getDurationSecs());

        if (now<actConf.getCanTakeFreeDurationSecs()+userAct.getStart()) {
            userAct.setFreeCumuDays(Time.dayOfYear(now*1000L));
            userAct.setTakeFreeRewardStaus(1);
        }


        storageManager.create(userAct);

        //检查合集先开时,累登后开始的情况
        UserActCollectionData userActCollectionData = ActCollectionService.instance.queryUserActByUid(userId);
        if(userActCollectionData!=null&& userActCollectionData.getSubStartTimeMap().get(ActCollectionType.CumuLoginForNu.id()) == null){
            ActCollectionActivityConf actCollectionActivityConf = ActCollectionActivityManager.instance.getCurrentConf();
            if(actCollectionActivityConf!=null) {
                userActCollectionData.getSubStartTimeMap().put(ActCollectionType.CumuLoginForNu.id(), now);
                userActCollectionData.getSubEndTimeMap().put(ActCollectionType.CumuLoginForNu.id(), now + actCollectionActivityConf.getSubActTypeConfMap().get(ActCollectionType.CumuLoginForNu.id()).getDurationSecs());
                ActCollectionService.instance.updateUserAct(userActCollectionData);
            }else{
                LoggerService.error("act cumulogin config error,uid:{}", userAct.getUserId());
                throw new IllegalArgumentException("act cumulogin config error,uid:"+userAct.getUserId());
            }

        }
        return userAct;
    }

    public void paySuccess(UserAcCumuLoginAct userAct) {
        userAct.setBuyStatus(GameEnums.BlackFridayBuyState.alreadyBuy.id());

        userAct.setCumuDays(1);
        userAct.setTakePaidRewardStaus(GameEnums.BlackFridayTaskStateEnum.COMPLETE.id());
        userAct.setPaiedLoginTime(Time.nowInt());
        CommonResponse.getMessage(userAct.getUserId()).getUpdate().actTips = ActivityTipService.getTips(userAct.getUserId());
        this.storageManager.update(userAct);
    }

    public void checkCityLevel(long userId){
        AcCumuLoginActivityConf currentActivity = AcCumuLoginActivityManager.instance.getCurrConf();
        if (currentActivity != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return;
            } else if (worldUser.getCityLevel() == currentActivity.getMinCityLv() ) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                processLogin(user);
                AcCumuLoginActivityManager.instance.syncAct(userId,worldUser.getLanguage());

                ActCollectionActivityConf actCollectionActivityConf = ActCollectionActivityManager.instance.getCurrentConf();
                if(actCollectionActivityConf!=null){
                    UserActCollectionData userActCollectionData = ActCollectionService.instance.queryUserAct(userId, actCollectionActivityConf.getBase().getId());
                    int now = Time.nowInt();

                    if(userActCollectionData!=null && userActCollectionData.getEndTime() > now){
                        userActCollectionData.getSubStartTimeMap().put(ActCollectionType.CumuLoginForNu.id(), now);
                        int endTime = now+actCollectionActivityConf.getSubActTypeConfMap().get(ActCollectionType.CumuLoginForNu.id()).getDurationSecs();
                        userActCollectionData.getSubEndTimeMap().put(ActCollectionType.CumuLoginForNu.id(), endTime);
                        ActCollectionService.instance.updateUserAct(userActCollectionData);
                    }
                }
            }
        }
    }



    /**
     * 玩家上线时调用本方法处理玩家数据
     *
     * @param user
     * @return
     */
    public void processLogin(UserInfo user) {
        AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getCurrConf();
        if (acCumuLoginActivityConf == null) {
            LoggerService.debug("act collecton cumu login SUB act conf not exists:uid:{}", user.getId());
            return;
        }

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if(worldUser==null || worldUser.getCityLevel()<acCumuLoginActivityConf.getMinCityLv()){
            LoggerService.debug("worldUser is null = {}, or city lv not enough:{}, need lv:{}",
                    worldUser!=null?worldUser.getId():null, worldUser!=null?worldUser.getMilitaryLevel():0,acCumuLoginActivityConf.getMinCityLv());
            return;
        }

        UserAcCumuLoginAct userAct = getOrCreateUserAct(user.getId(), acCumuLoginActivityConf);
        int loginTime = Time.nowInt();
        int nowDayOfYear = Time.dayOfYear(loginTime * 1000L);
        int lastFreeLoginDayOfYear = Time.dayOfYear(userAct.getFreeLoginTime() * 1000L);
        boolean isNeedUpdate = false;

        if (nowDayOfYear != lastFreeLoginDayOfYear) {
            if (loginTime<userAct.getTakrFreeEnd()) {
                userAct.setTakeFreeRewardStaus(1);
                userAct.setFreeLoginTime(loginTime);
                isNeedUpdate = true;
            }
        }


        if (userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id()) {
            int lastPaidLoginDayOfYear = Time.dayOfYear(userAct.getPaiedLoginTime() * 1000L);
            if (nowDayOfYear != lastPaidLoginDayOfYear && userAct.getTakePaidRewardStaus() == BlackFridayTaskStateEnum.GET_REWARD.id()) {
                //当在配置范围内时
                if (userAct.getCumuDays() + 1 < acCumuLoginActivityConf.getRuleConfMap().size()) {
                    userAct.setCumuDays(userAct.getCumuDays() + 1);
                    userAct.setTakePaidRewardStaus(BlackFridayTaskStateEnum.COMPLETE.id());
                    userAct.setPaiedLoginTime(loginTime);
                    isNeedUpdate = true;
                }
            }
        }
        if (isNeedUpdate) {
            this.storageManager.update(userAct);
        }
    }

    public List<Reward> takeFreeRwd(UserInfo user, UserAcCumuLoginAct userAct, AcCumuLoginActivityConf actConf) {
        int now = Time.nowInt();
        Assertion.isTrue(now<=userAct.getTakrFreeEnd(), RPCErrorType.ErrorDataError, "act collecton cumu login uid :%d,free reward is out of date," +
                "canot take, limit date time:, cur date time:%s", user.getId(),  now);
        userAct.setTakeFreeRewardStaus(2);
        userAct.setFreeLoginTime(Time.nowInt());

        RewardService.getInstance().giveRewards(user, actConf.getFreeRewards());

        this.storageManager.update(userAct);

        addGetRewardComLog(user.getId(), Time.nowInt(), 0);

        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());
        return actConf.getFreeRewards();
    }


    public List<Reward> takePaidRwd(UserInfo user, UserAcCumuLoginAct userAct, AcCumuLoginActivityConf actConf) {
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
            log.setLogName("act_collection_cumu_login");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("act_collection_cumu_login log error!");
        }
    }

    /****************************************************************************************以下部分为测试方法**************************************************/
    public void testClearUserDataByUid(long userId) {
        UserAcCumuLoginAct userAct = this.getUserActByUserId(userId);
        this.storageManager.delete(userAct);
        LoggerService.error("UserId {} user ac cumulogin is cleared.",userId);
    }

}
