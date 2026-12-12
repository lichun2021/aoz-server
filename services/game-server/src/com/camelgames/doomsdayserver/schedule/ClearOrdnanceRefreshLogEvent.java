package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserEndlessOrdnanceRefreshLog;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearOrdnanceRefreshLogEvent extends ScheduleEvent {
    public ClearOrdnanceRefreshLogEvent() {
        super(0);
    }

    /**
     * 按天：执行时间在凌晨12点靠谱
     * 保留三个月的数据
     */
    @Override
    public void exec() {
        long now = Time.nowLong();
        LoggerService.debug("check  clearordnancerefreshlogevent start:"+now);
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            long time = Time.nowLong() - 90*Time.Day;
            dbTool.executeUpdate("delete from " + UserEndlessOrdnanceRefreshLog.EntryTableName + " where refresh_time<" + time/1000, new Object[] {});
        } catch (Exception e) {
            LoggerService.error("check clearordnancerefreshlogevent error!", e);
        }
        LoggerService.debug("check  clearordnancerefreshlogevent end:"+Time.nowLong());
        LoggerService.debug("check  clearordnancerefreshlogevent cost total time="+ (Time.nowLong()-now));
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }
    
}
