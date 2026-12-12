package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearAllianceBuildingEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            long now = Time.nowLong();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Long> deadAllianceIds = dbTool.getJdbcTemplate().queryForList(
                    "select id from alliance where id not in(select distinct alliance_id from user_info where last_sync_time>unix_timestamp()-7*24*3600)", Long.class);
            if (deadAllianceIds.isEmpty()) {
                return;
            }
            deadAllianceIds = dbTool.getJdbcTemplate().queryForList("select distinct alliance_id from alliance_building where alliance_id in ("
                    + GameUtility.convertListToString(deadAllianceIds) + ") and demolished=0", Long.class);
            for (long allianceId : deadAllianceIds) {
                destoryAlli(allianceId);
            }
            LoggerService.debug("ClearAllianceBuildingEvent time : {} event", Time.nowLong() - now);
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private void destoryAlli(final long allianceId) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                long now = Time.nowLong();
                List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(allianceId);
                for (AllianceBuildingInfo buildingInfo : buildings) {
                    AllianceBuildingService.instance.destory(buildingInfo, false);
                    AllianceBuildingService.instance.addAllianceFlagLog(buildingInfo, 0, "dead_alli");
                }
                LoggerService.debug("ClearAllianceBuildingEvent time : {} alliance_id : {}", Time.nowLong() - now, allianceId);
            }

            @Override
            public String getId() {
                return "ClearAllianceBuildingEvent_destoryAlli_" + allianceId;
            }
        });
    }

}
