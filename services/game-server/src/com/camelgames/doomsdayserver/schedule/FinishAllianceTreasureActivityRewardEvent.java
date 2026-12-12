package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.service.AllianceTreasureActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.tools.Time;

public class FinishAllianceTreasureActivityRewardEvent extends ScheduleEvent {
    long activityId;
    Map<Long, List<Integer>> personalRewardLevelMap;
    Map<Long, List<Integer>> milestoneRewardLevelMap;
    long rewardTime;
    boolean firstRecursion;
    
    public FinishAllianceTreasureActivityRewardEvent(long activityId, long delay, Map<Long, List<Integer>> personalRewardLevelMap, Map<Long, List<Integer>> milestoneRewardLevelMap, long rewardTime, boolean firstRecursion) {
        super(delay);
        this.activityId = activityId;
        this.personalRewardLevelMap = personalRewardLevelMap;
        this.milestoneRewardLevelMap = milestoneRewardLevelMap;
        this.rewardTime = rewardTime;
        this.firstRecursion = firstRecursion;
    }
    
    @Override
    public String getId() {
        return String.format("%s_%d_%d", this.getClass().getName(), activityId, rewardTime);
    }
    
    @Override
    public void exec() {
        if (firstRecursion) {
            int paidPlayerLevel = AllianceTreasureActivityManager.instance.getPaidPlayerRewardLevel(activityId);
            if (paidPlayerLevel < 0) return;
            Map<Long, List<Integer>> personalReward = AllianceTreasureActivityService.instance.getUnreceivedPersonalRewardMap(activityId);
            Map<Long, List<Integer>> milestoneReward = AllianceTreasureActivityService.instance.getUnreceivedMilestoneRewardMap(activityId, paidPlayerLevel);
            this.personalRewardLevelMap = personalReward;
            this.milestoneRewardLevelMap = milestoneReward;
            this.rewardTime = Time.nowLong();
        }
        if (personalRewardLevelMap.size() > 0) {
            Entry<Long, List<Integer>> entry = personalRewardLevelMap.entrySet().iterator().next();
            long userId = entry.getKey();
            int rewardType = 1; // 个人奖励
            int rewardStatus = 2; // 0:未满足条件，1：满足条件，未领取 2：已领取
            int day = 0; // 对个人和联盟奖励，day参数不影响status
            for (Integer rewardLevel : entry.getValue()) {
                LoggerService.debug("FinishAllianceTreasureActivityRewardEvent personal reward activityId="+activityId+" userId="+userId+" rewardLevel="+rewardLevel);
                AllianceTreasureActivityManager.instance.sendUnreceivedPersonalRewardMail(userId, activityId, rewardLevel, rewardTime);
                AllianceTreasureActivityManager.instance.updateRewardReceiveStatus(userId, activityId, rewardType, rewardLevel, rewardStatus, day);
            }
            personalRewardLevelMap.remove(userId);
        }
        if (milestoneRewardLevelMap.size() > 0) {
            Entry<Long, List<Integer>> entry = milestoneRewardLevelMap.entrySet().iterator().next();
            long userId = entry.getKey();
            int rewardType = 2; // 联盟奖励
            int rewardStatus = 2; // 0:未满足条件，1：满足条件，未领取 2：已领取
            int day = 0; // 对个人和联盟奖励，day参数不影响status
            for (Integer rewardLevel : entry.getValue()) {
                LoggerService.debug("FinishAllianceTreasureActivityRewardEvent alliance reward activityId="+activityId+" userId="+userId+" rewardLevel="+rewardLevel);
                AllianceTreasureActivityManager.instance.sendUnreceivedMilestoneRewardMail(userId, activityId, rewardLevel, rewardTime);
                AllianceTreasureActivityManager.instance.updateRewardReceiveStatus(userId, activityId, rewardType, rewardLevel, rewardStatus, day);
            }
            milestoneRewardLevelMap.remove(userId);
        }
        if (personalRewardLevelMap.size() > 0 || milestoneRewardLevelMap.size() > 0) {
            ScheduleEventManager.instance.submit(new FinishAllianceTreasureActivityRewardEvent(activityId, 0, personalRewardLevelMap, milestoneRewardLevelMap, rewardTime, false));
        }
        else {
            AllianceTreasureActivityManager.instance.setFinalRewardSent(activityId);
        }
    }
}
