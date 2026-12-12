package com.camelgames.doomsdayserver.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomUser;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.storage.mysql.JdbcDBTool;

public class CrossKingdomWarDbToolManager {

    public static CrossKingdomWarDbToolManager instance = new CrossKingdomWarDbToolManager();

    public JdbcDBTool getDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public List<CrossKingdomServer> findServerList() {
        return getDbTool().queryList("select * from " + CrossKingdomServer.EntryTableName, CrossKingdomServer.class, new Object[] {});
    }

    public List<CrossKingdomWar> findWarList() {
        return getDbTool().queryList("select * from " + CrossKingdomWar.EntryTableName + " where attack_server_id=? or defend_server_id=?", CrossKingdomWar.class, new Object[] {
                ConstantConfig.server_id, ConstantConfig.server_id });
    }

    public List<CrossKingdomServerExt> findServerExtList() {
        return getDbTool().queryList("select * from " + CrossKingdomServerExt.EntryTableName, CrossKingdomServerExt.class, new Object[] {});
    }

    public List<CrossKingdomServerConfig> findServerConfigList() {
        return getDbTool().queryList("select * from " + CrossKingdomServerConfig.EntryTableName + " where status=1", CrossKingdomServerConfig.class, new Object[] {});
    }

    public CrossKingdomAlliance findAlliance(long allianceId) {
        return this.getDbTool().get(CrossKingdomAlliance.class, allianceId);
    }

    public List<Long> findAllAllianceIds() {
        return this.getDbTool().getJdbcTemplate().queryForList("select id from " + CrossKingdomAlliance.EntryTableName + " where server_id=" + ConstantConfig.server_id, Long.class);
    }

    public List<CrossKingdomAlliance> findAllAlliance() {
        return this.getDbTool().queryList("select * from " + CrossKingdomAlliance.EntryTableName + " where server_id=?", CrossKingdomAlliance.class, new Object[] { ConstantConfig.server_id });
    }

    public List<CrossKingdomUser> findAllUser() {
        return this.getDbTool().queryList("select * from " + CrossKingdomUser.EntryTableName + " where server_id=?", CrossKingdomUser.class, new Object[] { ConstantConfig.server_id });
    }

}
