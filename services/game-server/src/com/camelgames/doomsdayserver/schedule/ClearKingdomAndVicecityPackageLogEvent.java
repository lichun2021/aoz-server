package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomPackageLog;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityPackageLog;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearKingdomAndVicecityPackageLogEvent extends ScheduleEvent {

    @Override
    public void exec() {
    	JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        dbTool.getJdbcTemplate().update("delete from " + KingdomPackageLog.EntryTableName + " where use_time <= ?", new Object[] { (Time.nowLong() - 2 * Time.Week) / 1000 });
        dbTool.getJdbcTemplate().update("delete from " + ViceCityPackageLog.EntryTableName + " where use_time <= ?", new Object[] { (Time.nowLong() - 2 * Time.Week) / 1000 });
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
