package com.camelgames.doomsdayserver.supercarnival.schedules;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarKickEnemy;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class SuperCarnivalKickEnemyEvent extends ScheduleEvent {

    public SuperCarnivalKickEnemyEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted() || ConstantConfig.server_id == 0) {
            return;
        }
        long now = Time.nowLong();
        Set<Integer> validServerIds = SpaceWarService.instance.getValidServerIds(now);

        for (SuperCarnivalWar war : SuperCarnivalService.instance.getWarMap().values()) {
            if (war.getFinishTime() < now && now <= war.getFinishTime() + Time.Day) {
                long startTime = Time.nowLong();
                LoggerService.debug("super carnival war kick enemy start.");
                for (SuperCarnivalWarRealm realm : war.getRealmMap().values()) {
                    if (realm.isLocalRealm()) {
                        continue;
                    }
                    if (validServerIds.contains(realm.getServerId())) {
                        LoggerService.debug("SuperCarnivalKickEnemyEvent find valid war server id {}, not kick enemy!", realm.getServerId());
                        continue;
                    }

                    JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(realm.getServerId());
                    if (dbTool == null) {
                        continue;
                    }
                    List<Long> otherSvrUsers = dbTool.getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where jumped_server_id=" + ConstantConfig.server_id
                            + " order by id asc limit 20", Long.class);
                    if (otherSvrUsers.isEmpty()) {
                        continue;
                    }
                    CrossKingdomWarFightService.instance.leaveWar(otherSvrUsers);

                    RPCSuperCarnivalWarKickEnemy.Request request = new RPCSuperCarnivalWarKickEnemy.Request();
                    request.fromServerId = ConstantConfig.server_id;
                    request.toServerId = realm.getServerId();
                    request.warId = war.getId();
                    request.kickUserIds = otherSvrUsers;
                    GSService.instance.sendCrossRequest(request);
                    LoggerService.debug("super carnival war kick enemy end. time:{}", Time.nowLong() - startTime);
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
