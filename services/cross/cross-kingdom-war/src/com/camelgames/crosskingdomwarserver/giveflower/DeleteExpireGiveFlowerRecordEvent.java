package com.camelgames.crosskingdomwarserver.giveflower;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEvent;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerRecord;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

public class DeleteExpireGiveFlowerRecordEvent extends ScheduleEvent {

    @Override
    public String getId() {
        return this.getClass().getName();
    }

    @Override
    public void exec() {
        JdbcDBTool dbTool = GiveFlowerActivityService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
        String sql = "select id from " + GiveFlowerRecord.EntryTableName + " where send_time < ? limit 1000;";
        long param = Time.nowLong() - 30 * Time.Day;
        List<Map> resultMap = dbTool.getList(sql, new Object[] { param });
        List<Long> deleteIds = Lists.newArrayList();
        for (Map map : resultMap) {
            long id = (long)map.get("id");
            deleteIds.add(id);
        }
        if (!deleteIds.isEmpty()) {
            String idString = GameUtility.convertListToString(deleteIds);
            String deleteSql = "delete from " +  GiveFlowerRecord.EntryTableName + " where id in (" + idString + ");";
            dbTool.executeUpdate(deleteSql, new Object[] {});
            LoggerService.debug("process give flower delete success. delete id: {}", idString);
        }
    }
}
