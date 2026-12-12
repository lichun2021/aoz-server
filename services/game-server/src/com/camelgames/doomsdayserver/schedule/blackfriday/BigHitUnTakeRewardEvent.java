package com.camelgames.doomsdayserver.schedule.blackfriday;

import java.time.LocalDateTime;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;

/**
 * @Title: BigHitUnTakeRewardEvent
 * @ClassName: com.camelgames.doomsdayserver.schedule.blackfriday.BigHitUnTakeRewardEvent.java
 * @Description: 黑五暴击领取未领取奖励
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-26
 */
public class BigHitUnTakeRewardEvent extends ScheduleEvent {
    long activityId;

    public BigHitUnTakeRewardEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        LoggerService.debug("black friday big hit send reward not get begin :{}", LocalDateTime.now());

        BigHitActivityService.instance.checkRewardUnTake(activityId);

        LoggerService.debug("black friday big hit send reward not get finish :{}", LocalDateTime.now());
    }
}
