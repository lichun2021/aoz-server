package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.OfflineMsg;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearOfflineMsgEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            long time = Time.nowLong() - 2 * Time.Hour;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<OfflineMsg> list = dbTool.queryList("select * from " + OfflineMsg.EntryTableName + " where create_time<" + time, OfflineMsg.class, new Object[] {});
            for (OfflineMsg msg : list) {
                dbTool.delete(msg);
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

}
