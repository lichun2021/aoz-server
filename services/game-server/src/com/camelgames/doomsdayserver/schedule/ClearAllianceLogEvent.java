package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceLogItem;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceLogger;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearAllianceLogEvent extends ScheduleEvent {

    @SuppressWarnings("rawtypes")
    @Override
    public void exec() {
        try {
            int expireTime = (int) ((Time.nowLong() - ConstantConfig.alliance_log_expire_time * Time.Day) / 1000);
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            dbTool = GameStorageManager.getInstance().getDbTool();
            List<Map> rows = dbTool.getList("select id, alliance_id from " + AllianceLogItem.EntryTableName + " where time <= " + expireTime, new Object[] {});
            for (Map row : rows) {
                long id = ((Number) row.get("id")).longValue();
                long allianceId = ((Number) row.get("alliance_id")).longValue();
                AllianceLogger logger = AllianceService.instance.getAllianceLogger(allianceId);
                if (logger == null) {
                    AllianceService.instance.deleteAllianceLogItem(id);
                } else {
                    logger.removeItem(id);
                }

            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }
}
