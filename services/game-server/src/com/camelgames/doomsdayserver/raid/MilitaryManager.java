package com.camelgames.doomsdayserver.raid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class MilitaryManager {

    private static int maxMilitaryOpenServerId = 0;
    private static int maxPeakOpenServerId = 0;

    public static int getMaxMilitaryOpenServerId() {
        return maxMilitaryOpenServerId;
    }

    public static int getMaxPeakOpenServerId() {
        return maxPeakOpenServerId;
    }

    public static synchronized void loadFromActivityDB() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        final Map<Integer, Long> map = Maps.newHashMap();
        dbTool.getJdbcTemplate().query("select * from server_loop_open_time", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int serverId = rs.getInt("server_id");
                    long openTime = rs.getLong("open_time");
                    map.put(serverId, openTime);
                }
                return new Long(0);
            }
        });

        maxMilitaryOpenServerId = getMax(map, GlobalConf.instance.getAlliRaidOpenCondition());
        maxPeakOpenServerId = getMax(map, GlobalConf.instance.getAlliBattleOpenCondition());
    }

    private static int getMax(Map<Integer, Long> map, int param) {
        int tempPeak = 0;
        for (Entry<Integer, Long> ent : map.entrySet()) {
            if (ent.getValue() > 0) {
                long openTime = ent.getValue() + Time.Week * param;
                if (openTime <= Time.nowLong()) {
                    tempPeak = Math.max(tempPeak, ent.getKey());
                }
            }
        }
        return tempPeak;
    }

}
