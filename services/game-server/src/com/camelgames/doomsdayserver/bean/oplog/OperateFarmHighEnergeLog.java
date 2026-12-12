package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateFarmHighenerge_")
public class OperateFarmHighEnergeLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_farm_high_energe_log";

    protected int[] levelCounts = new int[9];

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        for (int level = 0; level < levelCounts.length; level++) {
            levelCounts[level] = rs.getInt("level_" + (level + 1));
        }
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "level_1", "level_2", "level_3", "level_4", "level_5", "level_6",
                "level_7", "level_8", "level_9"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, levelCounts[0], levelCounts[1], levelCounts[2], levelCounts[3], levelCounts[4],
                levelCounts[5], levelCounts[6], levelCounts[7], levelCounts[8] };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void logFarm(int level) {
        if (level < levelCounts.length) {
            levelCounts[level]++;
        } else {
            LoggerService.error("log farm high energe error! level too much!level={}", level);
        }
    }
}