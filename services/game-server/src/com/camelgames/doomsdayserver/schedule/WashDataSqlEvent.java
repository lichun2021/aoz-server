package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.service.ValveManager;

public class WashDataSqlEvent extends ScheduleEvent {

    public WashDataSqlEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            List<String> sqls = ValveManager.instance.getWashDataSql();
            for (String sql : sqls) {
                GameStorageManager.getInstance().getDbTool().executeUpdate(sql, new Object[] {});
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
