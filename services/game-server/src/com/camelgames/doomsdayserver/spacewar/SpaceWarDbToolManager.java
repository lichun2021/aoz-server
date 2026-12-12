package com.camelgames.doomsdayserver.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.spacewar.bean.RevengeEnemy;
import com.camelgames.doomsdayserver.spacewar.bean.RevengeWar;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceAlliance;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServer;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerCycleGroup;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceUser;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarAllianceScore;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarUserScore;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class SpaceWarDbToolManager {

    public static SpaceWarDbToolManager instance = new SpaceWarDbToolManager();

    public JdbcDBTool getDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public List<SpaceWar> findAllWar() {
        return findAllWar(ConstantConfig.server_id);
    }

    public List<SpaceWar> findAllWar(int serverId) {
        return this.getDbTool().queryList("select * from " + SpaceWar.EntryTableName + " where attack_server_id=? or defend_server_id=?", SpaceWar.class,
                new Object[] { serverId, serverId });
    }

    public List<SpaceServer> findAllServer() {
        return this.getDbTool().findAll(SpaceServer.class);
    }

    public List<SpaceServerExt> findAllServerExt() {
        return this.getDbTool().findAll(SpaceServerExt.class);
    }

    public SpaceAlliance findSpaceAlliance(long allianceId) {
        return this.getDbTool().get(SpaceAlliance.class, allianceId);
    }

    public SpaceWarUserScore findUserScore(long warId, long userId) {
        List<SpaceWarUserScore> list = this.getDbTool().queryList("select * from " + SpaceWarUserScore.EntryTableName + " where war_id=? and user_id=?", SpaceWarUserScore.class, new Object[] { warId,
                userId });
        return list.size() > 0 ? list.get(0) : null;
    }

    public SpaceWarAllianceScore findAlliScore(long warId, long allianceId) {
        List<SpaceWarAllianceScore> list = this.getDbTool().queryList("select * from " + SpaceWarAllianceScore.EntryTableName + " where war_id=? and alliance_id=?", SpaceWarAllianceScore.class,
                new Object[] { warId, allianceId });
        return list.size() > 0 ? list.get(0) : null;
    }

    public List<SpaceWarUserScore> findUserScoreList(long warId) {
        return this.getDbTool().queryList("select * from " + SpaceWarUserScore.EntryTableName + " where war_id=? order by score desc", SpaceWarUserScore.class, new Object[] { warId });
    }

    public List<SpaceWarAllianceScore> findAlliScoreList(long warId) {
        return this.getDbTool().queryList("select * from " + SpaceWarAllianceScore.EntryTableName + " where war_id=? order by score desc", SpaceWarAllianceScore.class, new Object[] { warId });
    }

    public SpaceServerCycleGroup findCycleGroup(int serverId) {
        return this.getDbTool().get(SpaceServerCycleGroup.class, serverId);
    }

    public void createCycleGroup(SpaceServerCycleGroup group) {
        this.getDbTool().save(group);
    }

    public void updateCycleGroup(SpaceServerCycleGroup group) {
        this.getDbTool().update(group);
    }

    public List<Long> findAllAllianceId() {
        return this.getDbTool().getJdbcTemplate().queryForList("select id from " + CrossKingdomAlliance.EntryTableName + " where server_id=" + ConstantConfig.server_id, Long.class);
    }

    public List<SpaceAlliance> findAllAlliance() {
        return this.getDbTool().queryList("select * from " + SpaceAlliance.EntryTableName + " where server_id=?", SpaceAlliance.class, new Object[] { ConstantConfig.server_id });
    }

    public List<SpaceUser> findAllUser() {
        return this.getDbTool().queryList("select * from " + SpaceUser.EntryTableName + " where server_id=?", SpaceUser.class, new Object[] { ConstantConfig.server_id });
    }

    public List<Long> findAllJoinWarUsers() {
        return this.getDbTool().getJdbcTemplate().queryForList("select distinct user_id from " + SpaceWarUserScore.EntryTableName + " where server_id=" + ConstantConfig.server_id, Long.class);
    }

    public void updateRevenge(RevengeWar rev) {
        this.getDbTool().update(rev);
    }

    public List<RevengeWar> findRevengeWars() {
        return this.getDbTool().queryList("select * from " + RevengeWar.EntryTableName + " where (atk_svr=? or def_svr=?) and start_time>?", RevengeWar.class,
                new Object[] { ConstantConfig.server_id, ConstantConfig.server_id, Time.nowLong() });
    }

    public List<RevengeEnemy> findRevengeEnemys() {
        return this.getDbTool().queryList("select * from " + RevengeEnemy.EntryTableName + " where atk_svr=?", RevengeEnemy.class,
                new Object[] { ConstantConfig.server_id });
    }

}
