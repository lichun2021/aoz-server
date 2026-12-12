package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.WorldMissionType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserRefugee;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ProsperConf;
import com.camelgames.doomsdayserver.configs.ProsperConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLog.RewardLogRequestType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCProsperLevelUp;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

import java.util.HashMap;
import java.util.Map;

public class RefugeeService {

    public static RefugeeService instance;

    protected GameStorageManager storageManager;

    public RefugeeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserRefugee refugee) {
        this.storageManager.create(refugee);
    }

    public void update(UserRefugee refugee) {
        int oldCount = refugee.getOldCount();
        int newCount = refugee.getCount();
        refugee.setOldCount(newCount);
        this.storageManager.update(refugee);
        ProsperConf oldConf = ProsperConfManager.instance.getConfByCount(oldCount);
        ProsperConf newConf = ProsperConfManager.instance.getConfByCount(newCount);
        if (oldConf != newConf) {
            UserInfo user = AccountService.instance.getUserInfo(refugee.getUserId());
            CityService.instance.refreshUserEffects(user);
            UserStatisticService.instance.refreshAcademyTech(user);
            if (oldCount < newCount) {
                OpenServerActivityService.instance.recordActivateVIPAndMonthlyCardStar3(refugee.getUserId());
                RPCProsperLevelUp.Response message = new RPCProsperLevelUp.Response();
                message.success = true;
                message.newLevel = newConf.getLevel();
                message.oldLevel = oldConf.getLevel();
                WorldMessageManager.instance.send(refugee.getUserId(), message);
                UserStageTaskService.instance.recordStageTask(refugee.getUserId(), StageTaskType.ProsperLevelUpgrade, newConf.getLevel());
            }
            Mails.sendProsperLevelChange(refugee.getUserId(), oldConf.getLevel(), newConf.getLevel());
        }

        CommonResponse.getUpdate(refugee.getUserId()).refugee = refugee.getCount();
    }

    public UserRefugee findRefugee(long userId) {
        UserRefugee refugee = this.storageManager.getCross(UserRefugee.class, userId);
        if(refugee != null){
            long now = System.currentTimeMillis();
            if (!Time.isSameDay(now, refugee.getRefreshTime())) {
                refugee.setRefreshTime(now);
                refugee.setLossCount(0);
                refugee.setMaxLossCount(0);
                this.storageManager.update(refugee);
            } 
        }
        return refugee;
    }

    public int getRefugeeCount(long userId) {
        return findRefugee(userId).getCount();
    }

    public void deltaRefugee(int deltaCount, UserInfo user) {
        UserRefugee refugee = this.findRefugee(user.getId());
        if (refugee.getCount() + deltaCount < 0) {
            this.update(refugee);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        int oldCount = refugee.getCount();
        int maxCount = CityService.instance.getUserEffectValue(user, TechEffectType.refugeeCount);
        int newCount = refugee.getCount() + deltaCount;
        int overflowCount = Math.max(0, newCount - maxCount);
        refugee.setCount(Math.min(maxCount, newCount));
        if(deltaCount > 0){
            WorldStageService.instance.recordRefugeeRescueChange(WorldMissionType.refugeeRescue, overflowCount > 0 ? maxCount - oldCount : deltaCount);
        }
        RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.refugee.id(), 0, deltaCount, RewardLogRequestType.DeltaReward, String.valueOf(refugee.getCount()), String.valueOf(overflowCount)));
        if (overflowCount != deltaCount) {
            this.update(refugee);
        }
    }

    public void checkRefugeeLimit(UserInfo user) {
        UserRefugee refugee = findRefugee(user.getId());
        int maxCount = CityService.instance.getUserEffectValue(user, TechEffectType.refugeeCount);
        if (refugee.getCount() > maxCount) {
            int deltaCount = maxCount - refugee.getCount();
            refugee.setCount(maxCount);
            RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.refugee.id(), 0, deltaCount, String.valueOf(refugee.getCount())));
            this.update(refugee);
        }
    }

    public void processLogin(UserInfo user) {
        UserRefugee refugee = findRefugee(user.getId());
        if (refugee == null) {
            refugee = new UserRefugee();
            refugee.setUserId(user.getId());
            this.create(refugee);
        } else {
            checkRefugeeLimit(user);
        }
    }

    //    public void refreshRefugeeLoss(long userId) {
    //        long now = System.currentTimeMillis();
    //        UserRefugee refugee = findRefugee(userId);
    //        if (!Time.isSameDay(now, refugee.getRefreshTime())) {
    //            refugee.setRefreshTime(now);
    //            refugee.setLossCount(0);
    //            this.storageManager.update(refugee);
    //        }
    //    }
    //
    public Map<Integer, Integer> getProsperEffect(UserInfo user) {
        UserRefugee refugee = this.findRefugee(user.getId());
        if (refugee == null) {
            return new HashMap<Integer, Integer>();
        }
        ProsperConf conf = ProsperConfManager.instance.getConfByCount(refugee.getCount());
        return conf != null ? conf.getEffectMap() : new HashMap<Integer, Integer>();
    }

    public int getUserProsperPower(UserInfo user) {
        UserRefugee refugee = this.findRefugee(user.getId());
        ProsperConf conf = ProsperConfManager.instance.getConfByCount(refugee.getCount());
        return conf != null ? conf.getFightPower() : 0;
    }

    public int processCityAttack(UserInfo user) {
        UserRefugee refugee = findRefugee(user.getId());
        int maxLossCount = refugee.getMaxLossCount();
        if (maxLossCount == 0) {
            int maxCount = CityService.instance.getUserEffectValue(user, TechEffectType.refugeeCount);
            maxLossCount = (int) (maxCount * GlobalConf.instance.getRefugeeCoverRatio());
            refugee.setMaxLossCount(maxLossCount);
        }

        if (refugee.getLossCount() >= maxLossCount || refugee.getCount() == 0) {
            return 0;
        }
        int lossCount = (int) Math.ceil(Math.pow(refugee.getCount(), GlobalConf.instance.getRefugeeLossRatioA()) * GlobalConf.instance.getRefugeeLossRatioB());
        lossCount = Math.min(lossCount, maxLossCount - refugee.getLossCount());
        lossCount = Math.min(lossCount, refugee.getCount());
        refugee.setLossCount(refugee.getLossCount() + lossCount);
        this.deltaRefugee(-lossCount, user);
        return lossCount;
    }
}