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
public class TeamRacingSendRankRewardEvent extends ScheduleEvent {
    long activityId;
    int oldGroup;

    public TeamRacingSendRankRewardEvent(long activityId, long delay, int oldGroup) {
        super(delay);
        this.activityId = activityId;
        this.oldGroup = oldGroup;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        LoggerService.debug("team racing send reward begin :{}", LocalDateTime.now());
        TeamRacingActivityState activityState = TeamRacingActivityManager.instance.getCurActivityState();
        if (activityState != null) {
            //队伍排名奖励
            if (activityState.getIsSendReward() == 0) {
                TeamRacingActivityManager.instance.sendActualRankReward();
                TeamRacingActivityManager.instance.sendRankingMail();

                //更新为已经发奖
                activityState.setIsSendReward(1);
                activityState.setUpdateTime(Time.nowInt());
                TeamRacingService.instance.updateActivityState(activityState);
            } else {
                LoggerService.error("team racing already send team rank reward, will not send team rank reward.");
            }

            //个人排名奖励
            if (activityState.getIsSendUserScoreRankRwds() == 0) {
                TeamRacingActivityManager.instance.sendUserActualRankReward();
                TeamRacingActivityManager.instance.sendUserScoreRankingMail();
                TeamRacingService.instance.updateActivityUserScoreRankStateWhenSuccess();
            } else {
                LoggerService.error("team racing state is already send user ranking reward, no send.");
            }
        } else {
            LoggerService.error("team racing send team rank reward error,state is null");
        }
        LoggerService.debug("teamracing send reward finish :{}", LocalDateTime.now());
    }
}
