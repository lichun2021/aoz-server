package com.camelgames.doomsdayserver.schedule;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.storage.mysql.JdbcDBTool;

public class LoadAppsflyerDataEvent extends ScheduleEvent {

    @SuppressWarnings("rawtypes")
    @Override
    public void exec() {
        try {

            int lastSyncAppsflyerTime = SystemConfigService.instance.getLastSyncAppsflyerDataTime();
            lastSyncAppsflyerTime = Math.max(lastSyncAppsflyerTime, ActivityConfManager.instance.getServerLoopOpenTime());
            JdbcDBTool activityDbTool = GameStorageManager.getInstance().getActivityDBTool();
            final JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            int maxTimestamp = (Integer) activityDbTool.getJdbcTemplate().query("select * from appsflyer_info where timestamp>? and server_id=? order by timestamp",
                    new Object[] { lastSyncAppsflyerTime, ConstantConfig.server_id }, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            int timestamp = 0;
                            while (rs.next()) {
                                long userId = rs.getLong("user_id");
                                String installTime = rs.getString("install_time");
                                String mediaSource = rs.getString("media_source");
                                String agency = rs.getString("agency");
                                String platform = rs.getString("platform");
                                String afChannel = rs.getString("af_channel");
                                String appsflyerId = rs.getString("appsflyer_device_id");
                                timestamp = rs.getInt("timestamp");
                                dbTool.getJdbcTemplate().update(
                                        "insert into appsflyer_info(user_id,appsflyer_device_id,install_time,media_source,agency,platform,af_channel,timestamp) value(?,?,?,?,?,?,?,?)",
                                        new Object[] { userId, appsflyerId, installTime, mediaSource, agency, platform, afChannel, timestamp });
                            }
                            return timestamp;
                        }
                    });
            if (maxTimestamp > 0) {
                SystemConfigService.instance.setLastSyncAppsflyerDataTime(maxTimestamp);
            }
        } catch (Exception e) {
            LoggerService.error("sync appsflyer data error", e);
        }
    }
}
