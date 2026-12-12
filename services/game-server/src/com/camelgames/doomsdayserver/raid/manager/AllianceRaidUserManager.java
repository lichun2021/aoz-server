package com.camelgames.doomsdayserver.raid.manager;

import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.storage.mysql.JdbcDBTool;

public class AllianceRaidUserManager {

    public static AllianceRaidUserManager instance = new AllianceRaidUserManager();

    private ConcurrentSkipListSet<Long> joinUsers = new ConcurrentSkipListSet<Long>();

    public synchronized void loadJoinRaids() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Long> list = dbTool.getJdbcTemplate().queryForList("select user_id from " + AllianceRaidArmy.EntryTableName + " where war_id>" + AllianceRaid.NO_RAID, Long.class);
        this.joinUsers = new ConcurrentSkipListSet<Long>(list);
    }

    public boolean isJoinRaid(long userId) {
        if (AllianceRaidService.isServerOpenRaid()) {
            if (userId == UserInfo.ADMIN_USER || userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
                return false;
            return joinUsers.contains(userId);
        }
        return false;
    }

    public void joinRaid(long userId) {
        this.joinUsers.add(userId);
    }

    public void finishRaid(long userId) {
        this.joinUsers.remove(userId);
    }

}
