package com.camelgames.doomsdayserver.schedule.blackfriday;

import java.time.LocalDateTime;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;

/**
 * @Title: ConnectLineActDealUnTakeRewardEvent
 * @ClassName: com.camelgames.doomsdayserver.schedule.blackfriday.ConnectLineActDealUnTakeRewardEvent.java
 * @Description: 自动检索用户未领取奖励
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-11-04
 */
public class ConnectLineActDealUnTakeRewardEvent extends ScheduleEvent {
    long activityId;

    public ConnectLineActDealUnTakeRewardEvent(long activityId, long delay) {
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
        LoggerService.debug("black friday connect line send reward not get begin :{}", LocalDateTime.now());

        ConnectLineActivityManager.instance.checkRewardUnTake(activityId);

        LoggerService.debug("black friday connect line send reward not get finish :{}", LocalDateTime.now());
    }
}
