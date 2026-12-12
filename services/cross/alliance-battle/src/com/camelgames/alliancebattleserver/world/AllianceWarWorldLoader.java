package com.camelgames.alliancebattleserver.world;

import java.util.List;
import java.util.Map;

import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.schedule.FinishTreatmentEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.replay.AllianceWarReplayService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.tools.Time;

public class AllianceWarWorldLoader {
    public static AllianceWarWorldLoader instance;
    JdbcDBTool dbTool;

    public AllianceWarWorldLoader() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void load() {
        long startTime = Time.nowLong();
        loadAlliBattleUserLock();
        LoggerService.debug("load userlock useTime:{}", (Time.nowLong() - startTime));

        startTime = Time.nowLong();
        loadWars();
        LoggerService.debug("load battle useTime:{}", (Time.nowLong() - startTime));

        startTime = Time.nowLong();
        loadWarInWatching();
        LoggerService.debug("load battle-watching-end useTime:{}", (Time.nowLong() - startTime));

        startTime = Time.nowLong();
        loadTreatmentEvents();
        LoggerService.debug("load treatment useTime:{}", (Time.nowLong() - startTime));

    }

    private void loadAlliBattleUserLock() {
        String sql = "select user_id from " + CrossUserArmy.EntryTableName + " where current_join_war_id > 0";
        List<Map> userLockList = dbTool.getList(sql, new Object[0]);
        for (Map m : userLockList) {
            long userId = ((Number) m.get("user_id")).longValue();
            AlliBattleUserLockManager.instance.tryTocreateUserLock(userId);
        }
    }

    private void loadWars() {
        String sql = "select id from " + AlliBattle.EntryTableName + " where  war_status in (?,?) and battle_server_id=?";
        List<Map> warList = dbTool.getList(sql, new Object[] { GameEnums.CrossWarStatus.waiting.id(), GameEnums.CrossWarStatus.fight.id(), AllianceWarConstantConfig.alli_battle_server_id });

        for (Map warItem : warList) {
            long warId = ((Number) warItem.get("id")).longValue();
            AllianceWarService.instance.startWar(warId);
        }
    }

    private void loadWarInWatching() {
        String sql = "select id from " + AlliBattle.EntryTableName + " where (war_status = ? ) and battle_server_id = ? and end_time > ? ";
        List<Map> warList = dbTool.getList(sql, new Object[] { GameEnums.CrossWarStatus.finish.id(), AllianceWarConstantConfig.alli_battle_server_id, Time.nowLong() - GlobalConf.instance
                .getAlliBattleLiveDelay() });

        for (Map warItem : warList) {
            long warId = ((Number) warItem.get("id")).longValue();
            AlliBattle alliBattle = AllianceWarService.instance.getDeclare(warId);
            AllianceWarReplayService.instance.tryToInitReplay(alliBattle);
        }

    }

    private void loadTreatmentEvents() {
        List<Map> resultMap = dbTool.getList("select a.user_id as uid, a.finish_time as ft from " + CrossUserArmy.EntryTableName + " a, " + AlliBattle.EntryTableName
                + " b where a.current_join_war_id=b.id and b.battle_server_id=?", new Object[] { AllianceWarConstantConfig.alli_battle_server_id });
        for (Map row : resultMap) {
            long userId = ((Number) row.get("uid")).longValue();
            long finishTime = ((Number) row.get("ft")).longValue();
            ScheduleEventManager.instance.submit(new FinishTreatmentEvent(userId, finishTime));
        }

    }

}
