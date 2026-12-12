package com.camelgames.doomsdayserver.cross;

import java.util.List;
import java.util.Set;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleCostItemSuccess;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliBattleServerConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.cross.bean.CrossUserWar;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AlliBattleDBToolManager {

    public static AlliBattleDBToolManager instance = new AlliBattleDBToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossAlliBattleDbTool();
    }

    public void updateAlliBattle(AlliBattle war) {
        this.getWriteDbTool().update(war);
    }

    public void createCrossAlliance(CrossAlliance alli) {
        this.getWriteDbTool().save(alli);
    }

    public void updateCrossAlliance(CrossAlliance alli) {
        this.getWriteDbTool().update(alli);
    }

    public void createCrossAllianceExt(CrossAllianceExt ext) {
        this.getWriteDbTool().save(ext);
    }

    public void createCrossUser(CrossUser user) {
        this.getWriteDbTool().save(user);
    }

    public void updateCrossUser(CrossUser user) {
        this.getWriteDbTool().update(user);
    }

    public void deleteCrossUser(CrossUser user) {
        this.getWriteDbTool().delete(user);
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossAlliBattleDbTool();
    }

    public List<CrossAlliance> findAlliancesList() {
        return getReadDbTool().findAll(CrossAlliance.class);
    }

    public List<CrossUser> findUsersByServers(Set<Integer> servers) {
        servers.add(ConstantConfig.server_id);
        String str = StringUtils.join(servers, ",");

        return getReadDbTool().queryList("select * from " + CrossUser.EntryTableName + " where server_id in (" + str + ")", CrossUser.class, new Object[] {});
    }

    public List<CrossUser> findUsersByAlliances(Set<Long> alliances) {
        List<CrossUser> list = Lists.newArrayList();
        if (alliances.size() > 0) {
            String str = StringUtils.join(alliances, ",");
            list = getReadDbTool().queryList("select * from " + CrossUser.EntryTableName + " where alliance_id in (" + str + ")", CrossUser.class, new Object[] {});
        }
        return list;
    }

    public List<AlliBattle> findAlliBattleList() {
        long time = Time.nowLong() - Time.Day;
        return getReadDbTool().queryList("select * from " + AlliBattle.EntryTableName + " where (attack_server_id=? and declare_time>=?) or (defend_server_id=? and declare_time>=?)", AlliBattle.class,
                new Object[] { ConstantConfig.server_id, time, ConstantConfig.server_id, time });
    }

    public AlliBattle findAlliBattle(long warId) {
        return getReadDbTool().findUniqueBy(AlliBattle.class, "id", warId);
    }

    public List<CrossUserArmy> findArmys() {
        return getReadDbTool().queryList("select * from " + CrossUserArmy.EntryTableName + " where server_id=" + ConstantConfig.server_id, CrossUserArmy.class, new Object[] {});
    }

    public CrossUserArmy findArmy(long userId) {
        return getReadDbTool().findUniqueBy(CrossUserArmy.class, "user_id", userId);
    }

    public List<Long> findJoinUsers() {
        return getReadDbTool().getJdbcTemplate().queryForList("select user_id from " + CrossUserArmy.EntryTableName + " where server_id=" + ConstantConfig.server_id + " and current_join_war_id>0",
                Long.class);
    }

    public List<Long> findCostRecordSuccess() {
        return getReadDbTool().getJdbcTemplate().queryForList("select distinct record_id from " + AlliBattleCostItemSuccess.EntryTableName + " where server_id=" + ConstantConfig.server_id,
                Long.class);
    }

    public List<CrossUserWar> findUserWars(long warId) {
        return getReadDbTool().queryList("select * from " + CrossUserWar.EntryTableName + " where war_id=" + warId, CrossUserWar.class, new Object[] {});
    }

    public List<CrossServerConfig> findServerList() {
        return getReadDbTool().queryList("select * from " + CrossServerConfig.EntryTableName + " where status=1", CrossServerConfig.class, new Object[] {});
    }
    
    public List<CrossAlliBattleServerConfig> findNormalServerList() {
        return getReadDbTool().queryList("select * from " + CrossAlliBattleServerConfig.EntryTableName + " where status=1", CrossAlliBattleServerConfig.class, new Object[] {});
    }

    public List<Long> findAllAllianceIds() {
        return this.getReadDbTool().getJdbcTemplate().queryForList("select id from " + CrossAlliance.EntryTableName + " where server_id=" + ConstantConfig.server_id, Long.class);
    }

    public List<CrossAlliance> findAllAlliance() {
        return this.getReadDbTool().queryList("select * from " + CrossAlliance.EntryTableName + " where server_id=?", CrossAlliance.class, new Object[] { ConstantConfig.server_id });
    }

    public List<CrossUser> findAllUser() {
        return this.getReadDbTool().queryList("select * from " + CrossUser.EntryTableName + " where server_id=?", CrossUser.class, new Object[] { ConstantConfig.server_id });
    }

    public CrossAllianceExt findAllianceExt(long allianceId) {
        return this.getReadDbTool().findUniqueBy(CrossAllianceExt.class, "id", allianceId);
    }

    public CrossAlliance findAlliance(long allianceId) {
        return this.getReadDbTool().findUniqueBy(CrossAlliance.class, "id", allianceId);
    }

}
