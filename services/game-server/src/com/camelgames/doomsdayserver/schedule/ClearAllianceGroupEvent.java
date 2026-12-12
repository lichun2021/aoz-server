package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.service.AllianceGroupService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

/**
 * 自动删除两周不活跃的组
 */
public class ClearAllianceGroupEvent extends ScheduleEvent {
    @Override
    public void exec() {
        try {
            long expireTime = Time.nowLong() - 2 * 7 * Time.Day;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

            List<AllianceGroup> groups = dbTool.queryList("select * from " + AllianceGroup.EntryTableName, AllianceGroup.class, new Object[] {});
            for (AllianceGroup group : groups) {
                if (group.getLastTime() < expireTime)
                    AllianceGroupService.instance.delete(group);
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

}
