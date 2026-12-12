package com.camelgames.doomsdayserver.spacewar.schedules;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarKickEnemy;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class SpaceWarKickEnemyEvent extends ScheduleEvent {

    public SpaceWarKickEnemyEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        long now = Time.nowLong();
        Set<Integer> validServerIds = SpaceWarService.instance.getValidServerIds(now);

        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
            if (war.getStatus() == SpaceWarStatus.Finish && war.getFinishTime() < now && now <= war.getFinishTime() + Time.Day) {
                if (validServerIds.contains(war.getOtherSvr())) {
                    LoggerService.debug("find valid war {}, not kick enemy!", war.getOtherSvr());
                    continue;
                }
                long startTime = Time.nowLong();
                LoggerService.debug("space war kick enemy start.");
                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(war.getOtherSvr());
                List<Long> otherSvrUsers = dbTool.getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where jumped_server_id=" + ConstantConfig.server_id
                        + " order by id asc limit 20", Long.class);
                if (otherSvrUsers.isEmpty()) {
                    continue;
                }
                CrossKingdomWarFightService.instance.leaveWar(otherSvrUsers);

                final RPCSTWarKickEnemy.Request request = new RPCSTWarKickEnemy.Request();
                request.fromServerId = ConstantConfig.server_id;
                request.toServerId = war.getOtherSvr();
                request.warId = war.getId();
                request.kickUserIds = otherSvrUsers;
                ScheduleEventManager.instance.submit(new ScheduleEvent() {
                    @Override
                    public void exec() {
                        GSService.instance.sendCrossRequest(request);
                    }
                });
                LoggerService.debug("space war kick enemy end. time:{}", Time.nowLong() - startTime);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
