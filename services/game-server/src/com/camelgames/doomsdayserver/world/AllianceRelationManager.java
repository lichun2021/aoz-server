package com.camelgames.doomsdayserver.world;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class AllianceRelationManager {

    public static AllianceRelationManager instance = new AllianceRelationManager();

    private AllianceRelationManager() {

    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        List<Map> resultMap = dbTool.getList("select alliance_id, target_alliance_id, relation from " + AllianceRelation.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            long allianceId = ((Number) row.get("alliance_id")).longValue();
            long targetAllianceId = ((Number) row.get("target_alliance_id")).longValue();
            int relation = ((Number) row.get("relation")).intValue();

            this.update(allianceId, targetAllianceId, relation);
        }
    }

    private ConcurrentHashMap<Long, ConcurrentHashMap<Long, Integer>> relationMap = new ConcurrentHashMap<Long, ConcurrentHashMap<Long, Integer>>();
    public ConcurrentHashMap<Long, ConcurrentHashMap<Long, Integer>> rejectMap = new ConcurrentHashMap<Long, ConcurrentHashMap<Long, Integer>>();

    public synchronized void update(long allianceId, long targetAllianceId, int relation) {
        ConcurrentHashMap<Long, Integer> map = relationMap.get(allianceId);
        if (map == null) {
            map = new ConcurrentHashMap<Long, Integer>();
            relationMap.put(allianceId, map);
        }
        map.put(targetAllianceId, relation);
    }

    public synchronized void remove(long allianceId, long targetAllianceId, int relation) {
        ConcurrentHashMap<Long, Integer> map = relationMap.get(allianceId);
        if (map != null) {
            map.remove(targetAllianceId);
        }
    }

    public synchronized void dismissAlliance(long allianceId) {
        for (ConcurrentHashMap<Long, Integer> temp : relationMap.values()) {
            temp.remove(allianceId);
        }

        relationMap.remove(allianceId);
    }

    public boolean isFamilyAlliance(long allianceId, long targetAllianceId) {
        boolean ret = false;
        if (allianceId != AllianceInfo.NO_ALLIANCE && targetAllianceId != AllianceInfo.NO_ALLIANCE && relationMap.containsKey(allianceId)) {
            ConcurrentHashMap<Long, Integer> map = relationMap.get(allianceId);
            if (map.containsKey(targetAllianceId)) {
                ret = map.get(targetAllianceId) == AllianceRelationType.family.id();
            }
        }
        return ret;
    }

    public boolean isAlly(long allianceId, long targetAllianceId) {
        boolean ret = false;
        if (allianceId != AllianceInfo.NO_ALLIANCE && targetAllianceId != AllianceInfo.NO_ALLIANCE && relationMap.containsKey(allianceId)) {
            ConcurrentHashMap<Long, Integer> map = relationMap.get(allianceId);
            if (map.containsKey(targetAllianceId)) {
                ret = map.get(targetAllianceId) == AllianceRelationType.ally.id();
            }
        }
        return ret;
    }

    public boolean isFamilyUser(long userId, long targetUserId) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.ADMIN_USER || userId == UserInfo.NPC_USER || targetUserId == UserInfo.NO_USER || targetUserId == UserInfo.ADMIN_USER
                || targetUserId == UserInfo.NPC_USER)
            return false;
        WorldUser wu1 = WorldUserManager.getInstance().getUserRead(userId);
        WorldUser wu2 = WorldUserManager.getInstance().getUserRead(targetUserId);
        if (wu1 == null || wu2 == null)
            return false;
        return this.isFamilyAlliance(wu1.getAllianceId(), wu2.getAllianceId());
    }

    public void clearRejectMap() {
        ConcurrentHashMap<Long, ConcurrentHashMap<Long, Integer>> newRejectMap = new ConcurrentHashMap<Long, ConcurrentHashMap<Long, Integer>>();
        for (Entry<Long, ConcurrentHashMap<Long, Integer>> first : this.rejectMap.entrySet()) {
            ConcurrentHashMap<Long, Integer> temp = new ConcurrentHashMap<Long, Integer>();
            for (Entry<Long, Integer> second : first.getValue().entrySet()) {
                if (second.getValue() + GlobalConf.instance.getAllianceRelationRejectCD() > Time.nowInt()) {
                    temp.put(second.getKey(), second.getValue());
                }
            }
            if (temp.size() > 0) {
                newRejectMap.put(first.getKey(), temp);
            }
        }

        this.rejectMap = newRejectMap;
    }

    public synchronized boolean isReject(long allianceIdA, long allianceIdB) {
        boolean reject = false;
        try {
            if (this.rejectMap.containsKey(allianceIdA) && this.rejectMap.get(allianceIdA).containsKey(allianceIdB)) {
                int lastRejectTime = this.rejectMap.get(allianceIdA).get(allianceIdB);
                reject = lastRejectTime + GlobalConf.instance.getAllianceRelationRejectCD() > Time.nowInt();
            }
        } catch (Exception exp) {

        }

        return reject;
    }

    public synchronized void reject(long allianceIdA, long allianceIdB) {
        ConcurrentHashMap<Long, Integer> temp = this.rejectMap.get(allianceIdA);
        if (temp == null) {
            temp = new ConcurrentHashMap<Long, Integer>();
            this.rejectMap.put(allianceIdA, temp);
        }
        temp.put(allianceIdB, Time.nowInt());
    }

    public synchronized void removeReject(long allianceIdA, long allianceIdB) {
        ConcurrentHashMap<Long, Integer> temp = this.rejectMap.get(allianceIdA);
        if (temp != null) {
            temp.remove(allianceIdB);
        }
    }

}
