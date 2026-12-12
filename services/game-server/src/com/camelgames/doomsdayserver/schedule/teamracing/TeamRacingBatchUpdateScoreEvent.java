package com.camelgames.doomsdayserver.schedule.teamracing;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.cross.bean.teamracing.TeamRacingGlobalScore;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * @Title: TeamRacingBatchUpdateScoreEvent
 * @ClassName: com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingBatchUpdateScoreEvent.java
 * @Description: 组队竞赛分值定时合并更新事件累
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-08-06
 */
public class TeamRacingBatchUpdateScoreEvent extends ScheduleEvent {

    private static final AtomicLong orderIdx = new AtomicLong(1L);
    private static final ConcurrentSkipListMap<Long, TeamRacingGlobalScore> userUpdateScoreMap = new ConcurrentSkipListMap<>();

    public TeamRacingBatchUpdateScoreEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(userUpdateScoreMap.keySet());
        Map<Long, TeamRacingGlobalScore> scoreMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            TeamRacingGlobalScore order = userUpdateScoreMap.get(orderId);
            scoreMap.put(order.getTeamId(), order);
            userUpdateScoreMap.remove(orderId);
        }

        for (TeamRacingGlobalScore score : scoreMap.values()) {
            TeamRacingActivityState state = TeamRacingService.instance.getActivityState(TeamRacingActivityManager.instance.getCurrentActivityId());
            JdbcDBTool dbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
            List<TeamRacingGlobalScore> list = dbTool.queryList("select * from " + TeamRacingGlobalScore.EntryTableName + " where team_id=? and " +
                    "activity_id=? and group_id = ? and server_id = ?", TeamRacingGlobalScore.class, new Object[]{score.getTeamId(), score.getActivityId(),
                    state.getGroupId(), score.getServerId()});
            boolean update = list.size() > 0;
            if (update) {
                score.setId(list.get(0).getId());
                dbTool.update(score);
            } else {
                dbTool.save(score);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void addRecord(TeamRacingGlobalScore score) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("team racing beach event update score", score.getTeamId(), score.getScore());
            userUpdateScoreMap.put(orderIdx.incrementAndGet(), score);
        }
    }

}
