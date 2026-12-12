package com.camelgames.doomsdayserver.merge.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.merge.record.ClassRecord;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;

public class MysqlBatchSaveTransactionEvent extends TransactionScheduleEvent{
    JdbcDBTool target;
    ClassRecord record;
    Exception exception;
    List<Object[]> batchList = new ArrayList<Object[]>();
    String sql;
    int count = 0;

    public MysqlBatchSaveTransactionEvent( final JdbcDBTool target, final ClassRecord record, String sql, final List<Object[]> batchList, int count) {
        this.target = target;
        this.registJdbcTool(target);
        this.record = record;
        this.batchList.addAll(batchList);
        this.sql = sql;
        this.count = count;
    }

    @Override
    public void exec() {
        if (batchList.size() > 0) {
            for (Object[] values : batchList) {
                target.getJdbcTemplate().update(sql, values);
            }
        }
        record.targetCount.getAndAdd(count);
        LoggerService.debug(record.getClassName() + "  " + record.targetCount + "/" + record.totalCount);
        batchList.clear();
        LoggerService.debug(record.getClassName() + "  " + record.targetCount + "/" + record.totalCount);
        if (record.targetCount.intValue() >= record.totalCount.intValue()) {
            record.finished = true;
        }
       
    }

}
