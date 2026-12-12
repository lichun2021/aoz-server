package com.camelgames.doomsdayserver.supercarnival;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalMatch;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalUserScoreInCCLog;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarAlli;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobAlli;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobScoreLog;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarUser;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Maps;

public class SuperCarnivalDbToolManager {

    public static SuperCarnivalDbToolManager instance = new SuperCarnivalDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public Map<Integer, SuperCarnivalWarRealm> findCarnivalWarRealm(long warId) {
        Map<Integer, SuperCarnivalWarRealm> map = Maps.newHashMap();
        List<SuperCarnivalWarRealm> list = this.getReadDbTool().queryList("select * from " + SuperCarnivalWarRealm.EntryTableName + " where war_id=" + warId,
                SuperCarnivalWarRealm.class, new Object[] {});
        for (SuperCarnivalWarRealm l : list) {
            map.put(l.getServerId(), l);
        }
        return map;
    }

    public void updateCarnivalWarRealm(SuperCarnivalWarRealm server) {
        this.getWriteDbTool().update(server);
    }

    public ConcurrentMap<Long, SuperCarnivalWar> loadSpecifyWars(List<Long> warIds) {
        ConcurrentMap<Long, SuperCarnivalWar> map = Maps.newConcurrentMap();
        if (!warIds.isEmpty()) {
            List<SuperCarnivalWar> warList = this.getReadDbTool().queryList("select * from " + SuperCarnivalWar.EntryTableName + " where id in (" + GameUtility.convertListToString(warIds) + ")",
                    SuperCarnivalWar.class, new Object[] {});
            for (SuperCarnivalWar war : warList) {
                map.put(war.getId(), war);
            }

            List<SuperCarnivalWarRealm> realmList = this.getReadDbTool().queryList("select * from " + SuperCarnivalWarRealm.EntryTableName + " where war_id in (" + GameUtility.convertListToString(
                    warIds) + ")", SuperCarnivalWarRealm.class, new Object[] {});
            for (SuperCarnivalWarRealm realm : realmList) {
                SuperCarnivalWar war = map.get(realm.getWarId());
                if (war != null) {
                    war.addRealm(realm);
                }
            }
        }
        return map;
    }

    public void createWarUser(SuperCarnivalWarUser warUser) {
        this.getWriteDbTool().save(warUser);
    }

    public void updateWarUser(SuperCarnivalWarUser warUser) {
        this.getWriteDbTool().update(warUser);
    }

    public SuperCarnivalWarUser findWarUser(long warId, long userId) {
        List<SuperCarnivalWarUser> list = this.getReadDbTool().queryList("select * from " + SuperCarnivalWarUser.EntryTableName + " where war_id=? and user_id=?", SuperCarnivalWarUser.class,
                new Object[] { warId, userId });
        return list.size() > 0 ? list.get(0) : null;
    }

    public void createWarAlli(SuperCarnivalWarAlli warAlli) {
        this.getWriteDbTool().save(warAlli);
    }

    public void updateWarAlli(SuperCarnivalWarAlli warAlli) {
        this.getWriteDbTool().update(warAlli);
    }

    public SuperCarnivalWarAlli findWarAlli(long warId, long alliId) {
        List<SuperCarnivalWarAlli> list = this.getReadDbTool().queryList("select * from " + SuperCarnivalWarAlli.EntryTableName + " where war_id=? and alliance_id=?", SuperCarnivalWarAlli.class,
                new Object[] { warId, alliId });
        return list.size() > 0 ? list.get(0) : null;
    }

    public SuperCarnivalWarRealm findWarRealm(long warId, int serverId) {
        List<SuperCarnivalWarRealm> list = this.getReadDbTool().queryList("select * from " + SuperCarnivalWarRealm.EntryTableName + " where war_id=? and server_id=?", SuperCarnivalWarRealm.class,
                new Object[] { warId, serverId });
        return list.size() > 0 ? list.get(0) : null;
    }

    public void updateWarRealm(SuperCarnivalWarRealm warRealm) {
        this.getWriteDbTool().update(warRealm);
    }

    public SuperCarnivalMatch findMatch(long weekStartTime, int serverId) {
        List<SuperCarnivalMatch> list = this.getReadDbTool().queryList(
                "select * from " + SuperCarnivalMatch.EntryTableName + " where server_id=? and week_start_time=?", SuperCarnivalMatch.class,
                new Object[] { serverId, weekStartTime });
        return list.isEmpty() ? null : list.get(0);
    }

    public void createMatch(SuperCarnivalMatch match) {
        this.getWriteDbTool().save(match);
    }
    
    public SuperCarnivalWarRobAlli findWarRobAlli(long warId, long alliId) {
        List<SuperCarnivalWarRobAlli> list = this.getWriteDbTool().queryList("select * from " + SuperCarnivalWarRobAlli.EntryTableName + " where war_id=? and alliance_id=?", SuperCarnivalWarRobAlli.class,
                new Object[] { warId, alliId });
        return list.size() > 0 ? list.get(0) : null;
    }

    public List<Long> findWarAllis(long warId) {
        List<SuperCarnivalWarRobAlli> list = this.getWriteDbTool().queryList("select * from " + SuperCarnivalWarRobAlli.EntryTableName + " where war_id = ?", SuperCarnivalWarRobAlli.class, new Object[] { warId });
        return list.stream().map(SuperCarnivalWarRobAlli::getAllianceId).collect(Collectors.toList());
    }
    /**
         * 本服的
     * @param warId
     * @return
     */
    public List<SuperCarnivalWarRobAlli> findWarRobAllisByWarId(long warId) {
        List<SuperCarnivalWarRobAlli> list = this.getWriteDbTool().queryList("select * from " + SuperCarnivalWarRobAlli.EntryTableName + " where war_id=? and server_id =?", SuperCarnivalWarRobAlli.class,
                new Object[] { warId , ConstantConfig.server_id});
        return list;
    }
    
    /**
	     * 所有的
	 * @param warId
	 * @return
	 */
    public List<SuperCarnivalWarRobAlli> findAllWarRobAllisByWarId(long warId) {
        List<SuperCarnivalWarRobAlli> list = this.getReadDbTool().queryList("select * from " + SuperCarnivalWarRobAlli.EntryTableName + " where war_id=? ", SuperCarnivalWarRobAlli.class,
                new Object[] { warId });
        return list;
    }
    
    public void createWarRobAlli(SuperCarnivalWarRobAlli warRobAlli) {
        this.getWriteDbTool().save(warRobAlli);
    }

    public void updateWarRobAlli(SuperCarnivalWarRobAlli warRobAlli) {
        this.getWriteDbTool().update(warRobAlli);
    }
    
    public SuperCarnivalWarRobScoreLog findWarRobScoreLog(long warId, long alliId) {
        List<SuperCarnivalWarRobScoreLog> list = this.getWriteDbTool().queryList("select * from " + SuperCarnivalWarRobScoreLog.EntryTableName + " where war_id=? and alliance_id=?", SuperCarnivalWarRobScoreLog.class,
                new Object[] { warId, alliId });
        return list.size() > 0 ? list.get(0) : null;
    }
    
    public void createWarRobScoreLog(SuperCarnivalWarRobScoreLog warRobScoreLog) {
        this.getWriteDbTool().save(warRobScoreLog);
    }
    
    public void updateWarRobScoreLog(SuperCarnivalWarRobScoreLog warRobScoreLog) {
        this.getWriteDbTool().update(warRobScoreLog);
    }
    
    public SuperCarnivalUserScoreInCCLog findUserScoreInCCLog(long warId, long userId) {
        List<SuperCarnivalUserScoreInCCLog> list = this.getWriteDbTool().queryList("select * from " + SuperCarnivalUserScoreInCCLog.EntryTableName + " where war_id=? and user_id=?", SuperCarnivalUserScoreInCCLog.class,
                new Object[] { warId, userId });
        return list.size() > 0 ? list.get(0) : null;
    }
    
    public void createUserScoreInCCLog(SuperCarnivalUserScoreInCCLog userScoreInCCLog) {
        this.getWriteDbTool().save(userScoreInCCLog);
    }
    
    public void updateUserScoreInCCLog(SuperCarnivalUserScoreInCCLog userScoreInCCLog) {
        this.getWriteDbTool().update(userScoreInCCLog);
    }
}
