package com.camelgames.valleywarserver.schedule;

import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
//import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyBattleReport;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.service.ValleyWarService;

public class ValleyClearBattleReportEvent extends ScheduleEvent {

    public ValleyClearBattleReportEvent() {
        super(Time.Hour);
    }

    @Override
    public void exec() {
//        try {
//            JdbcDBTool dbTool = ValleyWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
//            int dateId = ValleyBattleReport.getDateId(Time.nowLong() - (ConstantConfig.battle_report_expire_time + 1) * Time.Day);
//            dbTool.getJdbcTemplate().update("delete from " + ValleyBattleReport.EntryTableName + " where date_id=" + dateId, new Object[] {});
//        } catch (Exception exp) {
//
//        } finally {
//            ScheduleEventManager.instance.submit(new ValleyClearBattleReportEvent());
//        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
