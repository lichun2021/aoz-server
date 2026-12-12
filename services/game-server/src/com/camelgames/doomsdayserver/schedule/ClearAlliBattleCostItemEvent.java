package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleCostItem;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearAlliBattleCostItemEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<AlliBattleCostItem> rows = dbTool.queryList("select * from " + AlliBattleCostItem.EntryTableName + " where cost_time<?", AlliBattleCostItem.class, new Object[] { Time.nowLong() - 30
                    * Time.Day });
            for (AlliBattleCostItem row : rows)
                dbTool.delete(row);
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
