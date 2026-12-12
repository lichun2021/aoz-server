package com.camelgames.doomsdayserver.legendwar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.legendwar.bean.LegendAlliInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerConfig;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagAlliance;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagServer;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagTask;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagUser;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class LegendWarDbToolManager {

    public static LegendWarDbToolManager instance = new LegendWarDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public LegendAlliInfo findAlli(long allianceId) {
        return this.getReadDbTool().get(LegendAlliInfo.class, allianceId);
    }

    public List<LegendAlliInfo> findAllAlli() {
        return this.getReadDbTool().queryList("select * from " + LegendAlliInfo.EntryTableName + " where server_id=?", LegendAlliInfo.class, new Object[] { ConstantConfig.server_id });
    }

    public List<LegendUserInfo> findAllUser() {
        return this.getReadDbTool().queryList("select * from " + LegendUserInfo.EntryTableName + " where server_id=?", LegendUserInfo.class, new Object[] { ConstantConfig.server_id });
    }

    public List<LegendServerConfig> findServerConfigList() {
        return this.getReadDbTool().queryList("select * from " + LegendServerConfig.EntryTableName + " where status=1", LegendServerConfig.class, new Object[] {});
    }

    public List<LegendWar> findLegendWarList() {
        return this.getReadDbTool().queryList("select a.* from " + LegendWar.EntryTableName + " a, " + LegendWarFlagServer.EntryTableName + " b where b.server_id=? and a.id=b.war_id;",
                LegendWar.class, new Object[] { ConstantConfig.server_id });
    }

    public List<LegendWarFlagServer> findLegendWarFlagServerList(Set<Long> warIds) {
        if (warIds.size() == 0)
            return new ArrayList<LegendWarFlagServer>();
        return this.getReadDbTool().queryList("select * from " + LegendWarFlagServer.EntryTableName + " where war_id in (" + GameUtility.convertListToString(warIds) + ")", LegendWarFlagServer.class,
                new Object[] {});
    }

    public List<LegendServerInfo> findAllServer() {
        return this.getReadDbTool().queryList("select * from " + LegendServerInfo.EntryTableName, LegendServerInfo.class, new Object[] {});
    }

    public void updateFlagServer(LegendWarFlagServer flag) {
        this.getWriteDbTool().update(flag);
    }

    public void updateFlagAlli(LegendWarFlagAlliance flag) {
        this.getWriteDbTool().update(flag);
    }

    public void updateFlagUser(LegendWarFlagUser flag) {
        this.getWriteDbTool().update(flag);
    }

    public void updateFlagTask(LegendWarFlagTask flag) {
        this.getWriteDbTool().update(flag);
    }

    public void saveLegendServerInfo(LegendServerInfo svr) {
        this.getWriteDbTool().save(svr);
    }

    public void updateLegendServerInfo(LegendServerInfo svr) {
        this.getWriteDbTool().update(svr);
    }

    public List<LegendWarFlagServer> findCurrentSvrFlagList() {
        return this.getReadDbTool().queryList("select * from " + LegendWarFlagServer.EntryTableName + " where server_id=?", LegendWarFlagServer.class, new Object[] { ConstantConfig.server_id });
    }

    public List<LegendWarFlagTask> findUserTasks(long warId, long userId, LegendWarStatus status) {
        return this.getReadDbTool().queryList("select * from " + LegendWarFlagTask.EntryTableName + " where war_id=? and user_id=? and status=?", LegendWarFlagTask.class, new Object[] { warId, userId,
                status.id() });
    }

    public List<Long> getScore(long warId, LegendWarStatus status) {
        List<Long> list = Lists.newArrayList();

        String scoreName = "";
        switch (status) {
        case Fight1:
            scoreName = "score1";
            break;
        case Fight2:
            scoreName = "score2";
            break;
        case Fight3:
            scoreName = "score3";
            break;
        case Fight4:
            scoreName = "score4";
            break;
        default:
            return list;
        }

        String userScoreSql = "select f.user_id as u, u.alliance_id as a, f." + scoreName + " as s from " + LegendWarFlagUser.EntryTableName + " f, " + LegendUserInfo.EntryTableName
                + " u where f.server_id=" + ConstantConfig.server_id + " and f.war_id=" + warId + " and f.user_id=u.id;";
        String alliScoreSql = "select f.alliance_id as a, f." + scoreName + " as s from " + LegendWarFlagAlliance.EntryTableName + " f where f.war_id=" + warId + " and f.server_id="
                + ConstantConfig.server_id;

        Map<Long, Long> alliScoreMap = Maps.newHashMap();
        List<Map> rows = this.getReadDbTool().getList(alliScoreSql, new Object[] {});
        for (Map row : rows) {
            long allianceId = ((Number) row.get("a")).longValue();
            long score = ((Number) row.get("s")).longValue();
            alliScoreMap.put(allianceId, score);
        }

        rows = this.getReadDbTool().getList(userScoreSql, new Object[] {});
        for (Map row : rows) {
            long userId = ((Number) row.get("u")).longValue();
            long allianceId = ((Number) row.get("a")).longValue();
            long score = ((Number) row.get("s")).longValue();
            list.add(userId);
            list.add(allianceId);
            list.add(score);
            if (alliScoreMap.containsKey(allianceId)) {
                list.add(alliScoreMap.get(allianceId));
            } else {
                list.add(0l);
            }
        }
        return list;
    }

    public LegendWar findWar(long warId) {
        return this.getReadDbTool().get(LegendWar.class, warId);
    }

    public LegendWarFlagServer findFlagServer(long id) {
        return this.getReadDbTool().get(LegendWarFlagServer.class, id);
    }

    public int findTickerRank(long warId, int index) {
        List<Integer> orders = this.getReadDbTool().getJdbcTemplate().queryForList("select server_id from " + LegendWarFlagServer.EntryTableName + " where war_id=" + warId + " order by score" + index
                + " desc, server_id asc", Integer.class);
        return orders.contains(ConstantConfig.server_id) ? orders.indexOf(ConstantConfig.server_id) + 1 : orders.size();
    }

}
