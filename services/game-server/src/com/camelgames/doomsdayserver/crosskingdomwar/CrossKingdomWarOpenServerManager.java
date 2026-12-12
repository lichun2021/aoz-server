package com.camelgames.doomsdayserver.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

public class CrossKingdomWarOpenServerManager {

    public static CrossKingdomWarOpenServerManager instance = new CrossKingdomWarOpenServerManager();

    private List<Integer> servers = Lists.newArrayList();

    public void loadWarServer() {
        try {
            List<Integer> newServers = GameStorageManager.getInstance().getActivityDBTool().getJdbcTemplate().queryForList("select server_id from server_open_cross_kingdom_war", Integer.class);
            servers = newServers;
        } catch (Exception exp) {
            LoggerService.error("load server_open_cross_kingdom_war error");
        }
    }

    public List<Integer> getServers() {
        return servers;
    }

}
