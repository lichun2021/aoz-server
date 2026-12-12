package com.camelgames.doomsdayserver.schedule.teamracing;

import java.time.LocalDateTime;

import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.tools.Time;

/**
 * @Title: TeamRacingSendRankRewardEvent
 * @ClassName: com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingSendRankRewardEvent.java
 * @Description: 发奖事件
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-10
 */
public class TeamRacingSendUnTakeRewardEvent extends ScheduleEvent {
    long activityId;

    public TeamRacingSendUnTakeRewardEvent(long activityId, long delay) {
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
        LoggerService.debug("team racing send reward not get begin :{}", LocalDateTime.now());
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            LoggerService.debug("team racing state not open :. ");
            return;
        }
        if (!state.isSendRewardPeriod()) {
            LoggerService.debug("team racing state not showState. returned!");
            return;
        }
        if (state.getIsSendLvlReward() == 1) {
            LoggerService.debug("team racing state send unget reward already finished. returned!");
            return;
        }
        TeamRacingService.instance.checkRewardUnTake();
        state.setIsSendLvlReward(1);
        state.setUpdateTime(Time.nowInt());
        TeamRacingService.instance.updateActivityState(state);
        LoggerService.debug("team racing send reward not get finish :{}", LocalDateTime.now());
    }
}
