package com.camelgames.doomsdayserver.raid.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;

public class CheckAllianceRaidJoinUserEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Integer> status = Lists.newArrayList(AllianceRaidStatus.finish.id(), AllianceRaidStatus.exception.id());
            List<Long> finished = dbTool.getJdbcTemplate().queryForList("select id from " + AllianceRaid.EntryTableName + " where status in (" + GameUtility.convertListToString(status) + ")",
                    Long.class);
            if (finished.size() > 0) {
                List<AllianceRaidArmy> armys = dbTool.queryList("select * from " + AllianceRaidArmy.EntryTableName + " where war_id in (?)", AllianceRaidArmy.class, new Object[] { GameUtility
                        .convertListToString(finished) });
                for (AllianceRaidArmy army : armys) {
                    army.reset();
                    dbTool.update(army);
                }
            }
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
