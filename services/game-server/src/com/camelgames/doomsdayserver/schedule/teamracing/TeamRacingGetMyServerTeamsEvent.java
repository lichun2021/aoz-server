package com.camelgames.doomsdayserver.schedule.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingTeamInfo;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.storage.mysql.JdbcDBTool;

/**
 * @Title: TeamRacingGetMyServerTeamsEvent
 * @ClassName: com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingGetMyServerTeamsEvent.java
 * @Description: 获取本服的team数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-09-28
 */
public class TeamRacingGetMyServerTeamsEvent extends ScheduleEvent {
    long activityId;

    public TeamRacingGetMyServerTeamsEvent() {
        super(0);
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        //LoggerService.debug("team racing get self team begin :{}", LocalDateTime.now());

        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf != null && actConf.getBase().isValid()) {
            TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
            if (state != null && state.isMatch()) {
                JdbcDBTool dbTool = TeamRacingService.instance.getStorageManager().getDbTool();
                String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where  activity_id = ? order by total_color desc, total_lv desc, member_num " +
                        "desc";
                List<TeamRacingTeamInfo> teams = dbTool.queryList(sql, TeamRacingTeamInfo.class, new Object[]{actConf.getId()});
                List<TeamRacingTeamInfo> selfTeams = TeamRacingActivityManager.instance.getSelfTeamInfos();
                selfTeams.clear();
                for (TeamRacingTeamInfo t : teams) {
                    //LoggerService.debug("team racing get self team, add key:{}", t.getId());
                    selfTeams.add(t);
                }
            }
        }
        //LoggerService.debug("team racing get self team finish :{}", LocalDateTime.now());
    }
}
