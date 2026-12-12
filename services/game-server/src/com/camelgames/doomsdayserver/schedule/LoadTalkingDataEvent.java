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

public class LoadTalkingDataEvent extends ScheduleEvent {

    @SuppressWarnings("rawtypes")
    @Override
    public void exec() {
        try {

            int lastSyncTalkingDataTime = SystemConfigService.instance.getLastSyncTalkingDataTime();
            lastSyncTalkingDataTime = Math.max(lastSyncTalkingDataTime, ActivityConfManager.instance.getServerLoopOpenTime());
            JdbcDBTool activityDbTool = GameStorageManager.getInstance().getActivityDBTool();
            final JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            int maxTimestamp = (Integer) activityDbTool.getJdbcTemplate().query("select * from talkingdata where timestamp>? and server_id=? order by timestamp",
                    new Object[] { lastSyncTalkingDataTime, ConstantConfig.server_id }, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            int timestamp = 0;
                            while (rs.next()) {
                                long userId = rs.getLong("user_id");
                                String tdid = rs.getString("tdid");
                                String campaign = rs.getString("spname");
                                String mediaSource = rs.getString("adchannel");
                                timestamp = rs.getInt("timestamp");
                                dbTool.getJdbcTemplate().update("insert into talkingdata(user_id,tdid,campaign,media_source,timestamp) value(?,?,?,?,?)",
                                        new Object[] { userId, tdid, campaign, mediaSource, timestamp });
                            }
                            return timestamp;
                        }
                    });
            if (maxTimestamp > 0) {
                SystemConfigService.instance.setLastSyncTalkingDataTime(maxTimestamp);
            }
        } catch (Exception e) {
            LoggerService.error("sync talkingdata error", e);
        }
    }
}
