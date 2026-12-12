package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class RefreshAllianceMissionEvent extends ScheduleEvent {

    public RefreshAllianceMissionEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        long startTime = Time.startOfDay(Time.nowLong());
        long endTime = startTime + Time.Day;
        List<Long> alliances = dbTool.getJdbcTemplate().queryForList("select id from " + AllianceInfo.EntryTableName + " where alli_mission_refresh_time<" + (startTime / Time.Second)
                + " or alli_mission_refresh_time>" + (endTime / Time.Second), Long.class);
        for (long allianceId : alliances) {
            AllianceMissionService.instance.refreshAllianceMission(allianceId);
        }
        LoggerService.debug(this.getId() + " refresh alliance num :" + alliances.size());
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
