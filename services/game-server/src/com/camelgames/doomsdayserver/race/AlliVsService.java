package com.camelgames.doomsdayserver.race;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagBet;
import com.camelgames.doomsdayserver.race.schedule.CheckFlagUserEvent;
import com.camelgames.doomsdayserver.race.schedule.CheckFlagWarEvent;
import com.camelgames.doomsdayserver.race.schedule.LoadAlliVsDataEvent;
import com.camelgames.doomsdayserver.race.schedule.LoadAlliVsServerEvent;
import com.camelgames.doomsdayserver.race.schedule.UpdateAlliVsAllianceUserEvent;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class AlliVsService {

    public static AlliVsService instance = new AlliVsService();

    public void onBootstrap() {
        AlliVsDataManager.instance.loadServer();
        AlliVsDataManager.instance.loadAlliVsMap();
        AlliVsDataManager.instance.loadAlliVsBetLimit();

        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateAlliVsAllianceUserEvent(), Time.Minute * 5, Time.Minute * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadAlliVsServerEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadAlliVsDataEvent(), Time.Minute * 5, Time.Minute * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckFlagWarEvent(), Time.Minute / 2, Time.Minute / 2);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckFlagUserEvent(), Time.Minute, Time.Minute);
    }

    public List<Long> findActiveUser() {
        int activeTime = (int) ((Time.nowLong() - 4 * Time.Week) / Time.Second);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        return dbTool.getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where last_sync_time>=" + activeTime, Long.class);
    }

    public void addPromoteLog(long userId, long warId, List<Reward> rewards, String desc, int stage) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(warId), desc, String.valueOf(stage));
                log.setLogName("allivs_promote");
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add allivs promote log error");
        }
    }

    public void addBetLog(AlliVsFlagBet bet, String desc) {
        try {
            RewardLog log = new RewardLog(GlobalType.freeMojo.id(), 0, bet.getRetMojo(), String.valueOf(bet.getWarId()), String.valueOf(bet.getMojo()), String.valueOf(bet.getRoundId()), desc);
            log.setLogName("allivs_bet");
            RequestContext.addRewardLog(bet.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add allivs bet log error");
        }
    }

}
