package com.camelgames.doomsdayserver.supercycle;

import java.util.List;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperationUUID;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class SuperCycleUuidManager {

    public static SuperCycleUuidManager instance = new SuperCycleUuidManager();

    public GameStorageManager getStorageManager() {
        if (AccountService.instance != null && AccountService.instance.getStorageManager() != null) {
            return AccountService.instance.getStorageManager();
        }
        return GameStorageManager.getInstance();
    }

    public void checkDuplicate(List<SuperCycleBatchOperation> batchList) {
        for (SuperCycleBatchOperation op : batchList) {
            if (op.getUuidStr() == null || op.getUuidStr().isEmpty()) continue;
            getStorageManager().getDbTool().getJdbcTemplate().update(
                    "INSERT IGNORE INTO opening_cycle_uuid(war_id,uuid_s,uuid_t) VALUES(?,?,?)",
                    new Object[]{op.getWarId(),op.getUuidStr(),op.getUuidTime()});
        }
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                if (!Bootstrap.isStarted()) {
                    return;
                }
                List<Integer> dateIds = Lists.newArrayList();
                for (int i = 3; i <= 7; i++) {
                    int dateId = OperateLogService.instance.getDateId(Time.nowLong() - i * Time.Day);
                    dateIds.add(dateId);
                }
                SuperCycleUuidManager.instance.getStorageManager().getDbTool().executeUpdate("delete from " + SuperCycleBatchOperationUUID.EntryTableName + " where uuid_t in (" + GameUtility
                        .convertListToString(dateIds) + ")", new Object[] {});
            }

            @Override
            public String getId() {
                return SuperCycleUuidManager.class.getSimpleName();
            }
        }, Time.Minute * 10, Time.Minute * 10);
    }

}
