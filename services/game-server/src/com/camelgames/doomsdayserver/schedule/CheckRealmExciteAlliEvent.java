package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAlli;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.storage.mysql.JdbcDBTool;

public class CheckRealmExciteAlliEvent extends ScheduleEvent {

    public CheckRealmExciteAlliEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted() || ActivityConfManager.instance.getServerLoopOpenTime() == 0) {
            return;
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<UserRealmExciteAct> acts = dbTool.findAll(UserRealmExciteAct.class);
        boolean hasUnfinish = false;
        for (UserRealmExciteAct act : acts) {
            if (act.isTakeEffect()) {
                hasUnfinish = true;
                break;
            }
        }
        if (!hasUnfinish) {
            return;
        }
        List<Long> allianceIds = AllianceService.instance.getAllAllianceIds();
        for (UserRealmExciteAct act : acts) {
            if (act.isTakeEffect()) {
                List<Long> existAllianceIds = dbTool.getJdbcTemplate().queryForList("select alliance_id from " + UserRealmExciteAlli.EntryTableName + " where activity_id=" + act.getActivityId(),
                        Long.class);
                for (long aid : allianceIds) {
                    if (!existAllianceIds.contains(aid)) {
                        UserRealmExciteService.instance.refreshTaskAlli(aid, act.getActivityId());
                    }
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
