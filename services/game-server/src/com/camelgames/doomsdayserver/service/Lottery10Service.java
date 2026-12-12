package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.Lottery10ActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserLottery10Activity;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.service.activity.common.Lottery10ActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;

public class Lottery10Service {

    public static Lottery10Service instance;

    protected GameStorageManager storageManager;

    public Lottery10Service() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createInfo(UserLottery10Activity info) {
        this.storageManager.create(info);
    }

    public void updateInfo(UserLottery10Activity info) {
        this.storageManager.update(info);
    }

    public void deleteInfo(UserLottery10Activity info) {
        this.storageManager.delete(info);
    }

    public List<UserLottery10Activity> findInfos(long userId) {
        return this.storageManager.query(UserLottery10Activity.class, userId);
    }

    public UserLottery10Activity findInfo(long userId, long activityId) {
        List<UserLottery10Activity> infos = this.findInfos(userId);
        for (UserLottery10Activity info : infos) {
            if (info.getActivityId() == activityId) {
                return info;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        for (Lottery10ActivityConf conf : Lottery10ActivityManager.instance.getCurActs()) {
            this.refreshLottery10(user.getId(), conf);
        }
    }

    public void refreshLottery10(long userId, Lottery10ActivityConf conf) {
        UserLottery10Activity info = this.findInfo(userId, conf.getId());
        if (info == null) {
            info = new UserLottery10Activity();
            info.setUserId(userId);
            info.setActivityId(conf.getId());
            info.setEnterTime(Time.nowLong());
            this.createInfo(info);
        }
        if (Time.isSameDay(Time.nowLong(), info.getRefreshTime())) {
            return;
        }
        info.setRefreshNum(0);
        info.setRefreshTime(Time.nowLong());
        info.setConfId(conf.randomConfIds(info.getConfId()));
        info.setLotteryNum(0);
        this.updateInfo(info);
    }

    public void addLotteryLog(long userId,long lotteryTime, long activityId, int opType, int confId, Reward cost, Reward reward) {
        try {
            LogItem log = new LogItem();
            log.name = "lottery10_log";
            log.userId = userId;
            log.timestamp = lotteryTime;
            HashMap params = new HashMap();
            params.put("a", opType);
            params.put("b", confId);
            params.put("c", "");
            params.put("d", activityId);
            params.put("e", cost == null ? "" : "" + cost.getId());
            params.put("f", cost == null ? "" : "" + cost.getLevel());
            params.put("g", cost == null ? "" : "" + cost.getCount());
            params.put("h", reward == null ? "" : "" + reward.getId());
            params.put("i", reward == null ? "" : "" + reward.getLevel());
            params.put("j", reward == null ? "" : "" + reward.getCount());
            log.params = params;
            LoggerService.instance.getRequestLogger().log(log);
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }
    
    public void addLotteryLog10Count(long userId, long activityId, int opType, int confId, Reward cost, List<Reward> rewards) {
        try {
            LogItem log = new LogItem();
            log.name = "lottery10_log";
            log.userId = userId;
            log.timestamp = Time.nowLong();
            HashMap params = new HashMap();
            params.put("a", opType);
            params.put("b", confId);
            params.put("c", "");
            params.put("d", activityId);
            params.put("e", cost == null ? "" : "" + cost.getId());
            params.put("f", cost == null ? "" : "" + cost.getLevel());
            params.put("g", cost == null ? "" : "" + cost.getCount());
            params.put("h", rewards == null ? "" : "" + RewardUtil.to(rewards));
            log.params = params;
            LoggerService.instance.getRequestLogger().log(log);
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }

}
