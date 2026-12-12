package com.camelgames.doomsdayserver.schedule;
import java.util.List;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

public class LoadWorldAllianceEvent extends ScheduleEvent {

    @Override
    public void exec() {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        String sql = "select id from alliance";
        List<Long> ids = dbTool.getJdbcTemplate().queryForList(sql, Long.class);
        long time = Time.nowLong();
        for (Long allianceId : ids) {
            long time1 = Time.nowLong();
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (worldAlliance == null) {
                LoggerService.error("server boot LoadWorldAllianceEvent appear worldAlliance is null:{}", allianceId);
            }
            LoggerService.debug("load world alliance refresh alliance:{},useTime:{}", allianceId, Time.nowLong() - time1);
        }
        LoggerService.debug("load world alliance useTime:{}", Time.nowLong() - time);
    }

}
