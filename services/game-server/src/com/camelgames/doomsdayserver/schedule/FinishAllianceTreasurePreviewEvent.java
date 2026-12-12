package com.camelgames.doomsdayserver.schedule;

import java.util.Set;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.tools.Time;

public class FinishAllianceTreasurePreviewEvent extends ScheduleEvent {
    long activityId;
    Set<Long> userIdSet;
    long rewardTime;
    boolean firstRecursion;
    
    public FinishAllianceTreasurePreviewEvent(long activityId, long delay, Set<Long> userIdSet, long rewardTime, boolean firstRecursion) {
        super(delay);
        this.activityId = activityId;
        this.userIdSet = userIdSet;
        this.rewardTime = rewardTime;
        this.firstRecursion = firstRecursion;
    }
    
    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }
    
    @Override
    public void exec() {
        if (firstRecursion) {
            Set<Long> userIds = AllianceTreasureActivityManager.instance.getQualifiedUsers(this.activityId);
            this.userIdSet = userIds;
            this.rewardTime = Time.nowLong();
        }
        if (userIdSet.size() > 0) {
            Long userId = userIdSet.iterator().next();
            LoggerService.debug("FinishAllianceTreasurePreviewEvent activityId="+activityId+" qualified userId="+userId);
            AllianceTreasureActivityManager.instance.sendPreviewMail(userId, activityId, rewardTime);
            userIdSet.remove(userId);
            if (userIdSet.size() > 0) {
                ScheduleEventManager.instance.submit(new FinishAllianceTreasurePreviewEvent(activityId, 0, userIdSet, rewardTime, false));
            }
            else {
                AllianceTreasureActivityManager.instance.setPreviewMailSent(activityId);
            }
        }
        else {
            AllianceTreasureActivityManager.instance.setPreviewMailSent(activityId);
        }
    }
}
