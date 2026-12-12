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
        return AccountService.instance.getStorageManager();
    }

    public void checkDuplicate(List<SuperCycleBatchOperation> batchList) {
        String str = "";
        for (SuperCycleBatchOperation o : batchList) {
            if (o.getUuidStr().isEmpty()) {
                continue;
            }
            str += "'" + o.getUuidStr() + "',";
        }
        if (str.endsWith(",")) {
            str = str.substring(0, str.lastIndexOf(","));
        }
        if (str.isEmpty()) {
            return;
        }
        List<String> duplicate = this.getStorageManager().getDbTool().getJdbcTemplate().queryForList("select uuid_s from " + SuperCycleBatchOperationUUID.EntryTableName + " where uuid_s in (" + str
                + ")", String.class);

        // 如果报错告警,要手动执行sql清理数据(常发生在读写库切换时): 这个会不停的报错导致告警,但是不会造成脏数据,错误的数据
        // delete from super_cycle_war_batch_operation where uuid_s in (select uuid_s from super_cycle_war_batch_operation_uuid);
        Assertion.isTrue(duplicate.isEmpty(), "super_cycle_batch_event uuid %s duplicate", JSON.toJSONString(duplicate));

        for (SuperCycleBatchOperation o : batchList) {
            if (o.getUuidStr().isEmpty()) {
                continue;
            }
            SuperCycleBatchOperationUUID uuid = new SuperCycleBatchOperationUUID();
            uuid.setUuidStr(o.getUuidStr());
            uuid.setUuidTime(o.getUuidTime());
            getStorageManager().create(uuid);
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
