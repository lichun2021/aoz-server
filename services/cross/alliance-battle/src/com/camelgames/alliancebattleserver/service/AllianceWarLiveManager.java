package com.camelgames.alliancebattleserver.service;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleBestWar;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleRecommentWar;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class AllianceWarLiveManager {

    public static AllianceWarLiveManager instance = new AllianceWarLiveManager();

    private Map<Integer, Integer> languageMap = Maps.newHashMap();

    public AllianceWarLiveManager() {
        languageMap.put(0, GlobalConf.instance.getAlliBattleLiveUSUSNum()); // 英英0+0
        languageMap.put(1, GlobalConf.instance.getAlliBattleLiveCNUSNum()); // 中英1+0
        languageMap.put(2, GlobalConf.instance.getAlliBattleLiveCNCNNum()); // 中中1+1
    }

    public void load() {
        if (AllianceWarDeclareService.instance.isMinBattleServerId()) {
            long time = Time.nowLong();
            long startOfDay = Time.startOfDay(Time.nowLong());

            String recommentWarSql = "select id, attack_alliance_id as atk, defend_alliance_id as def from " + AlliBattle.EntryTableName + " where declare_time<=" + (startOfDay + Time.Week)
                    + " and war_status<" + CrossWarStatus.finish.id();
            List<Long> recommentWarIds = loadOrderOfWarIds(recommentWarSql);
            this.updateRecomment(recommentWarIds);
            LoggerService.debug("allibattlelive recomment : {} ms", Time.nowLong() - time);

            String bestWarSql = "select id, attack_alliance_id as atk, defend_alliance_id as def from " + AlliBattle.EntryTableName + " where declare_time>" + (startOfDay - Time.Week)
                    + " and declare_time<" + startOfDay + " and war_status=" + CrossWarStatus.finish.id();
            List<Long> bestWarIds = loadOrderOfWarIds(bestWarSql);
            this.updateBest(bestWarIds);

            time = Time.nowLong();
            LoggerService.debug("allibattlelive best : {} ms", Time.nowLong() - time);
        }
    }

    private List<Long> loadOrderOfWarIds(String sql) {
        List<Long> recommentWarIds = Lists.newArrayList();

        JdbcDBTool readDbTool = AllianceWarService.instance.getReadDbTool();
        List<Map> recommentWarRows = readDbTool.getList(sql, new Object[] {});

        Set<Long> alliIds = Sets.newHashSet();
        for (Map row : recommentWarRows) {
            long atkId = ((Number) row.get("atk")).longValue();
            long defId = ((Number) row.get("def")).longValue();
            alliIds.add(atkId);
            alliIds.add(defId);
        }
        Map<Long, Long> alliScoreMap = Maps.newHashMap();
        Map<Long, Integer> alliLangMap = Maps.newHashMap();
        List<Map> alliRows = Lists.newArrayList();
        if (alliIds.size() > 0) {
            alliRows = readDbTool.getList("select ca.id, cae.score as s, (case when ca.language=1 then 1 else 0 end) as l from " + CrossAlliance.EntryTableName + " ca, "
                    + CrossAllianceExt.EntryTableName + " cae where ca.id=cae.id and ca.id in (" + GameUtility.convertListToString(alliIds) + ")", new Object[] {});
        }
        for (Map row : alliRows) {
            long alliId = ((Number) row.get("id")).longValue();
            long score = ((Number) row.get("s")).longValue();
            int lang = ((Number) row.get("l")).intValue();
            alliScoreMap.put(alliId, score);
            alliLangMap.put(alliId, lang);
        }

        for (Entry<Integer, Integer> ent : languageMap.entrySet()) {
            int lang = ent.getKey();
            int limit = ent.getValue();

            final Map<Long, Long> warMap = Maps.newHashMap();
            for (Map row : recommentWarRows) {
                long warId = ((Number) row.get("id")).longValue();
                long atkId = ((Number) row.get("atk")).longValue();
                long defId = ((Number) row.get("def")).longValue();
                if (alliScoreMap.containsKey(atkId) && alliScoreMap.containsKey(defId)) {
                    long score = alliScoreMap.get(atkId) + alliScoreMap.get(defId);
                    int warLang = alliLangMap.get(atkId) + alliLangMap.get(defId);
                    if (lang == warLang) {
                        warMap.put(warId, score);
                    }
                }
            }

            List<Long> warIds = Lists.newArrayList(warMap.keySet());
            Collections.sort(warIds, new Comparator<Long>() {
                @Override
                public int compare(Long warId1, Long warId2) {
                    long s1 = warMap.get(warId1);
                    long s2 = warMap.get(warId2);
                    if (s1 == s2) {
                        return Long.compare(warId1, warId2);
                    }
                    return Long.compare(s2, s1);
                }
            });
            recommentWarIds.addAll(warIds.size() >= limit ? warIds.subList(0, limit) : warIds);
        }

        return recommentWarIds;
    }

    private void updateRecomment(Collection<Long> warIds) {
        JdbcDBTool writeDbTool = AllianceWarService.instance.getDbTool();
        writeDbTool.executeUpdate("delete from " + AlliBattleRecommentWar.EntryTableName + " where war_id>0", new Object[] {});
        for (long warId : warIds) {
            AlliBattleRecommentWar war = new AlliBattleRecommentWar();
            war.setWarId(warId);
            writeDbTool.save(war);
        }
    }

    private void updateBest(Collection<Long> warIds) {
        JdbcDBTool writeDbTool = AllianceWarService.instance.getDbTool();
        writeDbTool.executeUpdate("delete from " + AlliBattleBestWar.EntryTableName + " where war_id>0", new Object[] {});
        for (long warId : warIds) {
            AlliBattleBestWar war = new AlliBattleBestWar();
            war.setWarId(warId);
            writeDbTool.save(war);
        }
    }

}
