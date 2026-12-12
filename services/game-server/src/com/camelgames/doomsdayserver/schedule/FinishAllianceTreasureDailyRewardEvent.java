package com.camelgames.doomsdayserver.schedule;

import java.util.Set;

import com.camelgames.doomsdayserver.service.AllianceTreasureActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.tools.Time;

public class FinishAllianceTreasureDailyRewardEvent extends ScheduleEvent {
    long activityId;
    int day;
    Set<Long> userIdSet;
    long rewardTime;
    boolean firstRecursion;
    
    public FinishAllianceTreasureDailyRewardEvent(long activityId, long delay, int day, Set<Long> userIdSet, long rewardTime, boolean firstRecursion) {
        super(delay);
        this.activityId = activityId;
        this.userIdSet = userIdSet;
        this.day = day;
        this.rewardTime = rewardTime;
        this.firstRecursion = firstRecursion;
        // LoggerService.debug("FinishAllianceTreasureDailyRewardEvent constructor activityId="+this.activityId+", day="+this.day+", delay="+delay+", firstRecursion="+this.firstRecursion);
    }
    
    @Override
    public String getId() {
        return String.format("%s_%d_%d", this.getClass().getName(), activityId, day); // 要能唯一确定一个event
    }
    
    @Override
    public void exec() {
        if (firstRecursion) {
            this.rewardTime = Time.nowLong();
            // LoggerService.debug("FinishAllianceTreasureDailyRewardEvent activityId="+this.activityId+", day="+this.day+" first exec.");
            Set<Long> userIdSet = AllianceTreasureActivityService.instance.getDailyRewardUnreceivedUser(activityId, day);
            this.userIdSet = userIdSet;
        }
        if (userIdSet.size() > 0) {
            Long userId = userIdSet.iterator().next();
            int rewardType = 3; // 任务奖励
            int rewardStatus = 2; // 0:未满足条件，1：满足条件，未领取 2：已领取
            int rewardLevel = 0; // 对任务奖励，等级不起作用
            LoggerService.debug("FinishAllianceTreasureDailyRewardEvent activityId="+activityId+" qualified userId="+userId);
            AllianceTreasureActivityManager.instance.sendUnreceivedDailyRewardMail(userId, activityId, day, rewardTime);
            AllianceTreasureActivityManager.instance.updateRewardReceiveStatus(userId, activityId, rewardType, rewardLevel, rewardStatus, day);
            userIdSet.remove(userId);
            if (userIdSet.size() > 0) {
                ScheduleEventManager.instance.submit(new FinishAllianceTreasureDailyRewardEvent(activityId, 0, day, userIdSet, rewardTime, false));
            }
            else {
                AllianceTreasureActivityManager.instance.setDailyRewardSent(activityId, day);
            }
        }
        else {
            AllianceTreasureActivityManager.instance.setDailyRewardSent(activityId, day);
        }
    }
}
