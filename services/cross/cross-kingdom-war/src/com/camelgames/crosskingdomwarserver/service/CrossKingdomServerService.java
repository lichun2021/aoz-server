package com.camelgames.crosskingdomwarserver.service;

import java.util.List;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.tools.RandomElementFactory;

public class CrossKingdomServerService {

    public static CrossKingdomServerService instance;

    protected GameStorageManager storageManager;

    public CrossKingdomServerService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public int randomBattleServer() {
        List<Long> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + CrossKingdomServerConfig.EntryTableName + " where status=1",
                Long.class);
        RandomElementFactory<Long> factory = new RandomElementFactory<Long>();
        for (long serverId : servers) {
            factory.add(serverId, 1000);
        }
        return (int) (factory.isEmpty() ? ConstantConfig.server_id : factory.get());
    }

    public long minBattleServer() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForLong("SELECT min(id) FROM " + CrossKingdomServerConfig.EntryTableName + " where status=1");
    }

    public CrossKingdomServer findServer(int serverId) {
        return this.storageManager.get(CrossKingdomServer.class, serverId);
    }

    public CrossKingdomServerExt findServerExt(int serverId) {
        return this.storageManager.get(CrossKingdomServerExt.class, serverId);
    }

    public int getXpRank(int serverId) {
        List<Integer> list = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + CrossKingdomServerExt.EntryTableName
                + " where open_cross_war=1 order by xp desc;", Integer.class);
        return list.indexOf(serverId) + 1;
    }

}
