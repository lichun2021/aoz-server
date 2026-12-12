package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearBattleReportEvent extends ScheduleEvent {

    private static final int MAX_DELETE_COUNT = 3000;
    @SuppressWarnings("rawtypes")
    @Override
    public void exec() {
        try {
            int expireTime = (int) ((Time.nowLong() - ConstantConfig.battle_report_expire_time * Time.Day) / 1000);

            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

            //使用id主键索引，避免全表扫描
            long minId = dbTool.getJdbcTemplate().queryForLong("select min(id) from " + BattleReport.EntryTableName);
            int realDeleteCount = dbTool.getJdbcTemplate().update("delete from " + BattleReport.EntryTableName + " where start_time <= ? and id < ?",
                    new Object[] { expireTime, minId + MAX_DELETE_COUNT });
            LoggerService.debug("clear battle report event! real count={}, max count={}", realDeleteCount, MAX_DELETE_COUNT);
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

}
