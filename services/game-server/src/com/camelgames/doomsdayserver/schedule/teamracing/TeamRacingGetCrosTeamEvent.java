package com.camelgames.doomsdayserver.schedule.teamracing;

import java.util.Iterator;
import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingTeamInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.storage.mysql.JdbcDBTool;

/**
 * @Title: TeamRacingGetCrosTeamEvent
 * @ClassName: com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingGetCrosTeamEvent.java
 * @Description: 获取cross team信息
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-09-28
 */
public class TeamRacingGetCrosTeamEvent extends ScheduleEvent {

    public TeamRacingGetCrosTeamEvent() {
        super(0);

    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf != null && actConf.getBase().isValid()) {
            TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
            if (state != null && state.isMatch()) {
                if (SystemConfigService.instance.getTeamRacingLoadCrossTeamOnAndOff()) {
                    TeamRacingActivityManager.isNeedClearAll = true;
                    for (String sid : actConf.getCurGroupServerIds()) {
                        Integer sidInt = Integer.parseInt(sid);

                        if (sidInt == ConstantConfig.server_id) {
                            continue;
                        }
                        JdbcDBTool otherDbTool = TeamRacingService.instance.getStorageManager().getDbToolByServerId(sidInt);
                        if (otherDbTool == null) {
                            LoggerService.debug("team racing get sid dbtool error", sidInt);
                            continue;
                        }
                        String sql = "select * from " + TeamRacingTeamInfo.EntryTableName + " where  activity_id = ? order by total_color desc, total_lv desc, member_num " +
                                "desc limit 5";
                        List<TeamRacingTeamInfo> teams = otherDbTool.queryList(sql, TeamRacingTeamInfo.class, new Object[]{actConf.getId()});

                        List<TeamRacingTeamInfo> crossTeamInfos = TeamRacingActivityManager.instance.getCrossTeamInfos();
                        Iterator<TeamRacingTeamInfo> it = crossTeamInfos.iterator();
                        while (it.hasNext()) {
                            TeamRacingTeamInfo tmpTeamInfo = it.next();
                            if (tmpTeamInfo.getServerId() == sidInt) {
                                it.remove();
                            }
                        }

                        for (TeamRacingTeamInfo t : teams) {
                            crossTeamInfos.add(t);
                        }


                    }
                } else {
                    if (TeamRacingActivityManager.isNeedClearAll) {
                        TeamRacingActivityManager.instance.getCrossTeamInfos().clear();
                        TeamRacingActivityManager.isNeedClearAll = false;
                    }
                }
            }
        }
    }
}
