package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.UraniumCardInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.MonthCardConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.UraniumCardConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishUraniumCardBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class UraniumCardService {
    public static UraniumCardService instance;
    private GameStorageManager storageManager;
    
    public UraniumCardService() {
        instance = this;
    }
    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public void create(UraniumCardInfo info) {
        this.storageManager.create(info);
    }

    public void update(UraniumCardInfo info) {
        this.storageManager.update(info);
        UserInfo user = AccountService.instance.getUserInfo(info.getUserId());
        CommonResponse.addUpdateView(info.getUserId(), PaymentService.instance.createUraniumCardView(user));
    }

    public void delete(UraniumCardInfo info) {
        this.storageManager.delete(info);
    }
    
    public UraniumCardInfo getUraniumCardInfo(long userId) {
        return this.storageManager.getCross(UraniumCardInfo.class, userId);
    }
    
    public UraniumCardInfo createUraniumCardInfo(long userId) {
        UraniumCardInfo monthCard = new UraniumCardInfo();
        monthCard.setUserId(userId);
        monthCard.setStartTime(0);
        monthCard.setEndTime(0);
        monthCard.setLastRewardTime(Time.nowLong());
        storageManager.create(monthCard);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        CommonResponse.getUpdate(userId).add(PaymentService.instance.createUraniumCardView(user));
        return monthCard;
    }
    
    public int getTechEffectValue(UserInfo user, TechEffectType type, UraniumCardInfo info) {
        int count = 0;
        if (info != null && info.isTakeEffect()) {
            UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByChannel(user.getLoginChannel());
            count += conf == null ? 0 : conf.getEffectValue(type);
        }
        return count;
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        UraniumCardInfo info = getUraniumCardInfo(user.getId());
        if (info != null && info.isTakeEffect()) {
            UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByChannel(user.getLoginChannel());
            return conf.getEffectMap();
        } else {
            return null;
        }
    }
    
    public boolean isTakeEffect(UserInfo user) {
        UraniumCardInfo info = getUraniumCardInfo(user.getId());
        return info != null && info.isTakeEffect();
    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultMap = dbTool.getList("select user_id,end_time from " + UraniumCardInfo.EntryTableName + " where end_time>" + Time.nowLong(), new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long endTime = ((Number) row.get("end_time")).longValue();
            ScheduleEventManager.instance.submit(new FinishUraniumCardBuffEvent(userId, endTime));
        }

    }
    
    public void giveMonthCardReward(long userId) {
        UraniumCardInfo info = this.getUraniumCardInfo(userId);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByChannel(user.getLoginChannel());
        if (info.getLeftDays() > 0 && !info.hasGiveRewardToday()) {
            RewardService.getInstance().giveRewards(user, conf.getRewards());
            info.setLastRewardTime(Time.nowLong());
            this.update(info);
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
    }
}
