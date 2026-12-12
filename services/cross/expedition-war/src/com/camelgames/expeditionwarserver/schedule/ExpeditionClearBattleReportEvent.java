package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.mail.ActivityMonsterMail;
import com.camelgames.doomsdayserver.bean.mail.PveMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

public class ExpeditionClearBattleReportEvent extends ExpeditionScheduleEvent {

    @Override
    public void exec() {
        if (ExpeditionService.instance.isMinBattleServerId()) {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
            dbTool.getJdbcTemplate().update("delete from " + BattleReport.EntryTableName + " where start_time <= ?", new Object[] { (Time.nowLong() - ConstantConfig.battle_report_expire_time
                    * Time.Day) / 1000 });
            dbTool.getJdbcTemplate().update("delete from " + ActivityMonsterMail.EntryTableName + " where send_time <= ?", new Object[] { (Time.nowLong() - 2 * Time.Week) / 1000 });
            dbTool.getJdbcTemplate().update("delete from " + PveMail.EntryTableName + " where send_time <= ?", new Object[] { (Time.nowLong() - 2 * Time.Week) / 1000 });
            dbTool.getJdbcTemplate().update("delete from " + PvpMail.EntryTableName + " where send_time <= ?", new Object[] { (Time.nowLong() - 2 * Time.Week) / 1000 });
            dbTool.getJdbcTemplate().update("delete from " + SpyActiveMail.EntryTableName + " where send_time <= ?", new Object[] { (Time.nowLong() - 2 * Time.Week) / 1000 });
            dbTool.getJdbcTemplate().update("delete from " + SpyPassiveMail.EntryTableName + " where send_time <= ?", new Object[] { (Time.nowLong() - 2 * Time.Week) / 1000 });
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
