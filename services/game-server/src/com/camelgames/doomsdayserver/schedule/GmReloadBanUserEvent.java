package com.camelgames.doomsdayserver.schedule;

import java.util.Set;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Sets;

public class GmReloadBanUserEvent extends ScheduleEvent {

    public GmReloadBanUserEvent() {
        super(0);
    }

    @Override
    public void exec() {
        tryReload();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static synchronized void tryReload() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        JdbcDBTool actTool = GameStorageManager.getInstance().getActivityDBTool();
        JdbcDBTool gsTool = GameStorageManager.getInstance().getDbTool();
        if (gsTool == null || actTool == null) {
            return;
        }
        Set<Long> actList = Sets.newHashSet(actTool.getJdbcTemplate().queryForList("select distinct user_id from ban_user where ban_type=0 and server_id=" + ConstantConfig.server_id, Long.class));
        Set<Long> gsList = Sets.newHashSet(gsTool.getJdbcTemplate().queryForList("select user_id from gs_ban_user", Long.class));
        Set<Long> addList = Sets.difference(actList, gsList);
        Set<Long> deleteList = Sets.difference(gsList, actList);
        for (long uid : addList) {
            gsTool.executeUpdate("insert into gs_ban_user (`user_id`) VALUES ('" + uid + "')", new Object[] {});
        }
        if (deleteList.size() > 0) {
            gsTool.executeUpdate("delete from gs_ban_user where user_id in (" + GameUtility.convertListToString(deleteList) + ")", new Object[] {});
        }
    }

}
