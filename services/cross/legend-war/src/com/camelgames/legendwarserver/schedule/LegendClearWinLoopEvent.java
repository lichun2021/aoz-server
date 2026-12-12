package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagWin;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

public class LegendClearWinLoopEvent extends LegendScheduleEvent {

    @Override
    public void exec() {
        if (LegendService.instance.isMinBattleServerId()) {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
            dbTool.getJdbcTemplate().update("delete from " + LegendWarFlagWin.EntryTableName + " where time<= ?", new Object[] { (Time.nowLong() - 3 * Time.Day) / 1000 });
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
