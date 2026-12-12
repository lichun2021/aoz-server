package com.camelgames.alliancebattleserver.schedule;

import java.util.List;

import com.camelgames.alliancebattleserver.bean.AllianceWarReplayRecord;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReport;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReportResult;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

public class AllianceWarDeleteReplayRecordEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
            // 如果当前有盟战,那么不执行
            if (!WorldAllianceWarManager.instance.hasWar()) {
                long deleteTime = Time.nowLong() - 90 * Time.Day;
                int deleteIntTime = (int) (deleteTime / 1000);
                List<AlliBattle> battleList = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where win_alliance <> 0 and is_replay_delete = 0 and declare_time <= ? limit 0,100",
                        AlliBattle.class, new Object[] { deleteTime });
                for (AlliBattle war : battleList) {
                    if (war.isEnd()) {
                        LoggerService.debug("AllianceWarDeleteReplayRecordEvent delete alli_battle replay {}", war.getId());
                        war.setReplayDelete(true);
                        dbTool.update(war);

                        String sql = " delete from " + AllianceWarReplayRecord.EntryTableName + " where war_id = ?";
                        dbTool.executeUpdate(sql, new Object[] { war.getId() });

                        // 清空alliBattleReport
                        sql = "delete from " + AlliBattleReport.EntryTableName + " where war_id = ?";
                        dbTool.executeUpdate(sql, new Object[] { war.getId() });

                        // 清空alliBattleReportResult
                        sql = "delete from " + AlliBattleReportResult.EntryTableName + " where end_time < ? and end_time >0";
                        dbTool.executeUpdate(sql, new Object[] { deleteIntTime });

                        // 删除过期crossUserWar
                        //                        sql = "delete from " + CrossUserWar.EntryTableName + " where war_id= ?";
                        //                        dbTool.executeUpdate(sql, new Object[] { war.getId() });

                    }
                }

            }
        } catch (Exception e) {
            e.printStackTrace();

        }
    }
}
