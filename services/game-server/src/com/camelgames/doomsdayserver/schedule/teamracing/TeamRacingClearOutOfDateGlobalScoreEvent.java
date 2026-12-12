package com.camelgames.doomsdayserver.schedule.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.cross.bean.teamracing.TeamRacingGlobalScore;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;

/**
 * @Title: TeamRacingClearOutOfDateGlobalScoreEvent
 * @ClassName: com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingClearOutOfDateGlobalScoreEvent.java
 * @Description: 获取满足过期条件的数据进行必要的清理
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-11-22
 */
public class TeamRacingClearOutOfDateGlobalScoreEvent extends ScheduleEvent {

    public TeamRacingClearOutOfDateGlobalScoreEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug("team racing clear out of date data begin, time:{}", LocalDateTime.now());

        TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
        if (actConf == null) {
            LoggerService.debug("team racing clear out of date data complete,act is null, time:{}", LocalDateTime.now());
            return;
        }
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            LoggerService.debug("team racing clear out of date data complete,state is null, time:{}", LocalDateTime.now());
            return;
        }

        if (state.isMatch()) {
            if (!TeamRacingActivityManager.isNeedCheck) {
                LoggerService.debug("team racing clear out of date data complete, no need check any more, time:{}", LocalDateTime.now());
                return;
            }
            List<Long> actIds = TeamRacingActivityManager.instance.getHisActIds();

            if (actIds.size() < 4) {
                //变量标为
                TeamRacingActivityManager.isNeedCheck = false;
                return;
            }

            long thirdToLastActId = actIds.get(actIds.size() - 3);
            JdbcDBTool dbReadTool = GameStorageManager.getInstance().getReadCrossMineDbTool();
            JdbcDBTool dbWriteTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
            List<String> dataIds = loadPartOutOfDateDatas(dbReadTool, actIds.get(0), thirdToLastActId);
            String sqlParam = String.join(",", dataIds);

            if (dataIds.size() > 0) {
                String sql = "delete from " + TeamRacingGlobalScore.EntryTableName + " where id in (" + sqlParam + ")";
                LoggerService.debug("team racing del the data sql is :{}", sql);
                dbWriteTool.executeUpdate(sql, new Object[]{});
            } else {
                TeamRacingActivityManager.isNeedCheck = false;
            }
        } else {
            LoggerService.debug("team racing clear out of date data complete, not in match state,  time:{}", LocalDateTime.now());
        }


        LoggerService.debug("team racing clear out of date data complete, time:{}", LocalDateTime.now());
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private List<String> loadPartOutOfDateDatas(JdbcDBTool dbTool, long minActId, long maxActId) {
        return (List<String>) dbTool.getJdbcTemplate().query("select id from " + TeamRacingGlobalScore.EntryTableName + " where activity_id >= ? and activity_id < ? order by id asc limit 100",
                new Object[]{minActId, maxActId}, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<String> res = Lists.newArrayList();
                        while (rs.next()) {
                            res.add(String.valueOf(rs.getLong("id")));
                        }
                        return res;
                    }

                });
    }


}
