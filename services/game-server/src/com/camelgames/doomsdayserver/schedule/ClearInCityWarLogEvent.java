package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInCityTDLog;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearInCityWarLogEvent extends ScheduleEvent {
    public ClearInCityWarLogEvent() {
        super(0);
    }

    /**
     * 按天：执行时间在凌晨12点靠谱
     * 保留两个月的数据
     */
    @Override
    public void exec() {
        long now = Time.nowLong();
        LoggerService.debug("check  clearincitywarlogevent start:"+now);
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            long time = Time.nowLong() - 60*Time.Day;
            dbTool.executeUpdate("delete from " + UserInCityTDLog.EntryTableName + " where log_time<" + time, new Object[] {});
        } catch (Exception e) {
            LoggerService.error("check ClearInCityWarLogEvent error!", e);
        }
        LoggerService.debug("check  clearincitywarlogevent end:"+Time.nowLong());
        LoggerService.debug("check  clearincitywarlogevent cost total time="+ (Time.nowLong()-now));
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }
    
}
