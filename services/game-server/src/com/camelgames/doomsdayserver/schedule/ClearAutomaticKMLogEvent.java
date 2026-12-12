package com.camelgames.doomsdayserver.schedule;

import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonsterLog;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class ClearAutomaticKMLogEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            int time =  Time.nowInt() - (14 * Time.DailyTime);
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            String sql = "delete from " + AutomaticKillMonsterLog.EntryTableName + " where battle_time < " + time ;
            dbTool.getJdbcTemplate().update(sql, new Object[] {});

            
            
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

}
