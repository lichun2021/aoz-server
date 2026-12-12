package com.camelgames.alliancebattleserver.rank;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class CrossRankManager {

    public static CrossRankManager instance = new CrossRankManager();

    private CrossRank globalRank = new CrossRank();
    private ConcurrentHashMap<Integer, CrossRank> serverRank = new ConcurrentHashMap<Integer, CrossRank>();

    public synchronized void load() {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<Map> allianceList = dbTool.getList("select id, power, server_id from " + CrossAlliance.EntryTableName + " where dismiss=0", new Object[] {});
        List<Map> scoreList = dbTool.getList("select id, score from " + CrossAllianceExt.EntryTableName, new Object[] {});
        loadGlobal(allianceList, scoreList);
        loadServer(allianceList, scoreList);
    }

    private void loadGlobal(List<Map> allianceList, List<Map> scoreList) {
        Map<Long, Long> newPowerMap = Maps.newHashMap();
        Map<Long, Integer> newGlobalScoreMap = Maps.newHashMap();

        for (Map row : allianceList) {
            long allianceId = ((Number) row.get("id")).longValue();
            long power = ((Number) row.get("power")).longValue();
            newPowerMap.put(allianceId, power);
        }

        for (Map row : scoreList) {
            long allianceId = ((Number) row.get("id")).longValue();
            int score = ((Number) row.get("score")).intValue();
            if (newPowerMap.containsKey(allianceId)) {
                newGlobalScoreMap.put(allianceId, score);
            }
        }

        CrossRank newGlobalRank = new CrossRank();
        newGlobalRank.load(newPowerMap, newGlobalScoreMap);
        this.globalRank = newGlobalRank;
    }

    public void loadServer(List<Map> allianceList, List<Map> scoreList) {
        Map<Long, Long> newPowerMap = Maps.newHashMap();
        Map<Long, Integer> serverIdMap = Maps.newHashMap();
        Map<Integer, Map<Long, Integer>> newServerScoreMap = Maps.newHashMap();

        for (Map row : allianceList) {
            long allianceId = ((Number) row.get("id")).longValue();
            long power = ((Number) row.get("power")).longValue();
            int serverId = ((Number) row.get("server_id")).intValue();
            newPowerMap.put(allianceId, power);
            serverIdMap.put(allianceId, serverId);
        }

        for (Map row : scoreList) {
            long allianceId = ((Number) row.get("id")).longValue();
            int score = ((Number) row.get("score")).intValue();
            if (newPowerMap.containsKey(allianceId)) {
                int serverId = serverIdMap.get(allianceId);
                Map<Long, Integer> temp = newServerScoreMap.get(serverId);
                if (temp == null) {
                    temp = Maps.newHashMap();
                    newServerScoreMap.put(serverId, temp);
                }
                temp.put(allianceId, score);
            }
        }

        Set<Integer> servers = Sets.newHashSet(serverIdMap.values());
        ConcurrentHashMap<Integer, CrossRank> newServerRank = new ConcurrentHashMap<Integer, CrossRank>();
        for (int serverId : servers) {
            Map<Long, Integer> newTemp = newServerScoreMap.get(serverId);
            if (newTemp == null) {
                newTemp = Maps.newHashMap();
            }
            CrossRank temp = new CrossRank();
            temp.load(newPowerMap, newTemp);

            newServerRank.put(serverId, temp);
        }
        this.serverRank = newServerRank;
    }

    public int getGlobalRank(long allianceId) {
        return this.globalRank.getRank(allianceId) + 1;
    }

    public int getGlobalScore(long allianceId) {
        return this.globalRank.getScore(allianceId);
    }

    public int getServerRank(int serverId, long allianceId) {
        CrossRank cr = this.serverRank.get(serverId);
        return cr != null ? cr.getRank(allianceId) + 1 : -1;
    }

    public List<Long> topN(int n) {
        return this.globalRank.topN(n);
    }

    public List<Long> getAllRanksBySort(long allianceId) {
        return this.globalRank.getAllRanksBySort(allianceId);
    }

    /**
     * 复仇或者是搜索直接宣战的， 向上最多60名，向下最多30名。
     */
    public boolean isRankValid(long allianceId, long allianceId2) {
        int rank = CrossRankManager.instance.getGlobalRank(allianceId);
        int rank2 = CrossRankManager.instance.getGlobalRank(allianceId2);

        return rank2 <= rank + GlobalConf.instance.getAlliBattleMatchRankDown() && rank2 >= rank - GlobalConf.instance.getAlliBattleMatchRankUp();
    }

}
