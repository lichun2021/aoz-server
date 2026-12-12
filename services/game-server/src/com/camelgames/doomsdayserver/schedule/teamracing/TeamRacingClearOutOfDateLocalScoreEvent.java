package com.camelgames.doomsdayserver.schedule.teamracing;

import java.time.LocalDateTime;
import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.tools.Time;

/**
 * @Title: TeamRacingClearOutOfDateLocalScoreEvent
 * @ClassName: com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingClearOutOfDateLocalScoreEvent.java
 * @Description: 处理本服用户的过期数据的删除
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-12-02
 */
public class TeamRacingClearOutOfDateLocalScoreEvent extends ScheduleEvent {

    private final long activityId;

    public TeamRacingClearOutOfDateLocalScoreEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public void exec() {
        LoggerService.debug("team racing clear out of date local data begin, time:{}", LocalDateTime.now());
        long start = Time.nowLong();

        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf == null) {
            LoggerService.debug("team racing clear out of date data complete,act is null, time:{}", LocalDateTime.now());
            return;
        }
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            LoggerService.debug("team racing clear out of date data complete,state is null, time:{}", LocalDateTime.now());
            return;
        }

        if (state.isSendRewardPeriod()) {

            List<Long> actIds = TeamRacingActivityManager.instance.getHisActIds();
            if (actIds.size() < 4) {
                LoggerService.debug("team racing actIds is :{}, size is:{}", actIds, actIds.size());
                return;
            }

            long thirdToLastActId = actIds.get(actIds.size() - 3);

            TeamRacingService.instance.delOutOfDateUserData(actIds.get(0), thirdToLastActId);
        } else {
            LoggerService.debug("team racing clear out of date local data complete, not in show state,  time:{}", LocalDateTime.now());
        }


        LoggerService.debug("team racing clear out of date local data complete, time:{}, used:{}ms", LocalDateTime.now(), Time.nowLong() - start);
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }


}
