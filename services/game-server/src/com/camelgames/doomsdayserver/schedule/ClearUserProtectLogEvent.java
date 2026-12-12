package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserProtect;
import com.camelgames.doomsdayserver.bean.UserProtectLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.UserProtectConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ClearUserProtectLogEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            long now = Time.nowLong();

            List<Integer> levels = Lists.newArrayList(UserProtect.ProtectLevel2, UserProtect.ProtectLevel1);
            for (int index : levels) {
                UserProtectConf conf = ConfigManager.getInstance().getUserProtectConfMap().get(index);
                long expireTime = now - Time.Minute * conf.getDuration();
                dbTool.executeUpdate("delete from " + UserProtectLog.EntryTableName + " where log_time<" + expireTime, new Object[] {});
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

}
