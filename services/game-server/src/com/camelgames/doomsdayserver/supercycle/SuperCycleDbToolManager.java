package com.camelgames.doomsdayserver.supercycle;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleMatch;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarAlli;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarRealm;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarUser;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Maps;

public class SuperCycleDbToolManager {

    public static SuperCycleDbToolManager instance = new SuperCycleDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public SuperCycleWarRealm findSuperCycleServer(long warId, int serverId) {
        return findSuperCycleServerMap(warId).get(serverId);
    }

    public Map<Integer, SuperCycleWarRealm> findSuperCycleServerMap(long warId) {
        Map<Integer, SuperCycleWarRealm> ret = Maps.newHashMap();
        List<SuperCycleWarRealm> list = this.getReadDbTool().queryList("select * from " + SuperCycleWarRealm.EntryTableName + " where war_id=" + warId,
                SuperCycleWarRealm.class, new Object[] {});
        for (SuperCycleWarRealm l : list) {
            ret.put(l.getServerId(), l);
        }
        return ret;
    }

    public SuperCycleWarUser findSuperCycleUser(long warId, long userId) {
        List<SuperCycleWarUser> list = this.getReadDbTool().queryList("select * from " + SuperCycleWarUser.EntryTableName + " where war_id=" + warId + " and user_id=" + userId,
                SuperCycleWarUser.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public Map<Long, SuperCycleWarUser> findSuperCycleUserMap(long warId, Collection<Long> userIds) {
        Map<Long, SuperCycleWarUser> map = Maps.newHashMap();
        if (userIds.size() > 0) {
            List<SuperCycleWarUser> cycleUser = this.getReadDbTool().queryList("select * from " + SuperCycleWarUser.EntryTableName + " where war_id=" + warId + " and user_id in (" + GameUtility
                    .convertListToString(userIds) + ")", SuperCycleWarUser.class, new Object[] {});
            for (SuperCycleWarUser cu : cycleUser) {
                map.put(cu.getUserId(), cu);
            }
        }
        return map;
    }

    public void createSuperCycleUser(SuperCycleWarUser user) {
        this.getWriteDbTool().save(user);
    }

    public void updateSuperCycleUser(SuperCycleWarUser user) {
        this.getWriteDbTool().update(user);
    }

    public Map<Long, SuperCycleWarAlli> findSuperCycleAlliMap(long warId, Collection<Long> alliIds) {
        Map<Long, SuperCycleWarAlli> map = Maps.newHashMap();
        if (alliIds.size() > 0) {
            List<SuperCycleWarAlli> cycleUser = this.getReadDbTool().queryList("select * from " + SuperCycleWarAlli.EntryTableName + " where war_id=" + warId + " and alliance_id in (" + GameUtility
                    .convertListToString(alliIds) + ")", SuperCycleWarAlli.class, new Object[] {});
            for (SuperCycleWarAlli cu : cycleUser) {
                map.put(cu.getAllianceId(), cu);
            }
        }
        return map;
    }

    public SuperCycleWarAlli findSuperCycleAlli(long warId, long alliId) {
        List<SuperCycleWarAlli> list = this.getReadDbTool().queryList(
                "select * from " + SuperCycleWarAlli.EntryTableName + " where war_id=" + warId + " and alliance_id = " + alliId, SuperCycleWarAlli.class,
                new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public void createSuperCycleAlli(SuperCycleWarAlli user) {
        this.getWriteDbTool().save(user);
    }

    public void updateSuperCycleAlli(SuperCycleWarAlli user) {
        this.getWriteDbTool().update(user);
    }

    private static final Set<String> ALLOWED_REWARD_FLAGS = Collections.unmodifiableSet(new HashSet<String>(
            Arrays.asList("power_reward", "recruit_reward", "farm_reward", "npc_reward", "kill_reward", "carnival1_reward", "total_reward")));

    public void updateSuperCycleServer(SuperCycleWarRealm server) {
        this.getWriteDbTool().update(server);
    }

    /**
     * Atomically updates only the settled reward flag columns on super_cycle_war_realm
     * inside a dedicated cross-DB transaction (invoked only after game-DB commit succeeds).
     */
    public void markRealmRewardFlags(long warId, int serverId, List<String> flagColumns) {
        if (flagColumns == null || flagColumns.isEmpty()) {
            return;
        }
        StringBuilder sql = new StringBuilder("update ").append(SuperCycleWarRealm.EntryTableName).append(" set ");
        for (int i = 0; i < flagColumns.size(); i++) {
            String col = flagColumns.get(i);
            if (!ALLOWED_REWARD_FLAGS.contains(col)) {
                throw new IllegalArgumentException("Invalid super_cycle_war_realm reward flag: " + col);
            }
            if (i > 0) {
                sql.append(", ");
            }
            sql.append(col).append("=1");
        }
        sql.append(" where war_id=? and server_id=?");
        JdbcDBTool writeTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        writeTool.beginTransaction();
        try {
            writeTool.executeUpdate(sql.toString(), new Object[] { warId, serverId });
            writeTool.commitTransaction();
        } catch (Throwable t) {
            writeTool.rollbackTransaction();
            if (t instanceof RuntimeException) {
                throw (RuntimeException) t;
            }
            throw new RuntimeException(t);
        }
    }

    public SuperCycleTime findSuperCycleTime(int serverId) {
        List<SuperCycleTime> list = this.getReadDbTool().queryList("select * from " + SuperCycleTime.EntryTableName + " where server_id=" + serverId, SuperCycleTime.class, new Object[] {});
        for (SuperCycleTime l : list) {
            if (l.getServerId() == serverId) {
                return l;
            }
        }
        return null;
    }

    public void createSuperCycleTime(SuperCycleTime t) {
        this.getWriteDbTool().save(t);
    }

    public void updateSuperCycleTime(SuperCycleTime t) {
        this.getWriteDbTool().update(t);
    }

    public ConcurrentMap<Long, SuperCycleWar> loadSpecifyWars(List<Long> warIds) {
        ConcurrentMap<Long, SuperCycleWar> map = Maps.newConcurrentMap();
        if (!warIds.isEmpty()) {
            List<SuperCycleWar> warList = this.getReadDbTool().queryList("select * from " + SuperCycleWar.EntryTableName + " where id in (" + GameUtility.convertListToString(warIds) + ")",
                    SuperCycleWar.class, new Object[] {});
            for (SuperCycleWar war : warList) {
                map.put(war.getId(), war);
            }

            List<SuperCycleWarRealm> realmList = this.getReadDbTool().queryList("select * from " + SuperCycleWarRealm.EntryTableName + " where war_id in (" + GameUtility.convertListToString(warIds)
                    + ")", SuperCycleWarRealm.class, new Object[] {});
            for (SuperCycleWarRealm realm : realmList) {
                SuperCycleWar war = map.get(realm.getWarId());
                if (war != null) {
                    war.addRealm(realm);
                }
            }
        }
        return map;
    }

    public ConcurrentMap<Long, SuperCycleWar> loadServerWars(int serverId) {
        List<Long> warIds = this.getReadDbTool().getJdbcTemplate()
                .queryForList("select distinct war_id from " + SuperCycleWarRealm.EntryTableName + " where server_id=" + ConstantConfig.server_id, Long.class);
        return SuperCycleDbToolManager.instance.loadSpecifyWars(warIds);
    }

    public SuperCycleMatch findMatch(long weekStartTime, int serverId) {
        List<SuperCycleMatch> list = this.getReadDbTool().queryList("select * from " + SuperCycleMatch.EntryTableName + " where server_id=? and week_start_time=?", SuperCycleMatch.class,
                new Object[] { serverId, weekStartTime });
        return list.isEmpty() ? null : list.get(0);
    }

    public void createMatch(SuperCycleMatch match) {
        this.getWriteDbTool().save(match);
    }
    
}
