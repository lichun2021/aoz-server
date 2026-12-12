package com.camelgames.alliancebattleserver.service;

import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.alliancebattleserver.rank.CrossRankManager;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AllianceWarDeclareRefreshService {

    private static Set<Long> calcWarTime(long relativeStartTime, long relativeEndTime, long requestTime) {
        Set<Long> specifyWarTime = Sets.newHashSet();
        int offsetDays = (int) ((relativeStartTime - requestTime) / Time.Day);
        if (offsetDays > 0) {
            requestTime += offsetDays * Time.Day;
        }
        while (requestTime > relativeStartTime) {
            requestTime -= Time.Day;
        }
        while (requestTime < relativeEndTime) {
            for (long time = requestTime; time < requestTime + AllianceWarDeclareTimeService.instance.unit * 5; time += AllianceWarDeclareTimeService.instance.unit) {
                if (time >= Time.nowLong() && AllianceWarDeclareTimeService.instance.isValidTimeInThisWeek(time)) {
                    specifyWarTime.add(time);
                }
            }
            requestTime += Time.Day;
        }
        return specifyWarTime;
    }

    public static List<ViewAlliance> refreshAlliance(long attackAllianceId, long requestTime) {
        List<ViewAlliance> views = Lists.newArrayList();
        List<Long> defendAllinaceIdList = CrossRankManager.instance.getAllRanksBySort(attackAllianceId);
        if (defendAllinaceIdList.size() == 0)
            return views;
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        if (defendAllinaceIdList.size() > 0) {
            defendAllinaceIdList = dbTool.getJdbcTemplate().queryForList("select id from " + CrossAlliance.EntryTableName + " where id in (" + GameUtility.convertListToString(defendAllinaceIdList)
                    + ") and demolish=0 and dismiss=0 and power>=" + GlobalConf.instance.getCrossWarMinAlliancePower(), Long.class);
        }
        if (defendAllinaceIdList.size() == 0)
            return views;

        long now = Time.nowLong();
        long relativeStartTime = Time.startOfWeek(now) - Time.Week;
        long relativeEndTime = Time.startOfWeek(now) + Time.Week * AllianceWarDeclareTimeService.instance.getRelativeEndWeek(0l, 0l);
        Set<Long> weekStarts = Sets.newHashSet();
        for (long temp = relativeStartTime; temp < relativeEndTime; temp += Time.Week) {
            weekStarts.add(temp);
        }

        Set<Long> specifyWarTime = calcWarTime(relativeStartTime, relativeEndTime, requestTime);

        Map<Long, Set<Long>> invalids = Maps.newHashMap();
        invalids.put(attackAllianceId, new HashSet<Long>());
        for (long defId : defendAllinaceIdList) {
            invalids.put(defId, new HashSet<Long>());
        }

        // 获取休战时间
        List<Map> rowMap = dbTool.getList("select id, start_truce from " + CrossAllianceExt.EntryTableName + " where id in (" + unionStr(attackAllianceId, defendAllinaceIdList) + ")",
                new Object[] {});
        for (Map row : rowMap) {
            long aid = ((Number) row.get("id")).longValue();
            long truceTime = ((Number) row.get("start_truce")).intValue() * Time.Second;

            int offsetDays1 = (int) ((relativeStartTime - truceTime) / Time.Day);
            if (offsetDays1 > 0) {
                truceTime += offsetDays1 * Time.Day;
            }
            while (truceTime > relativeStartTime) {
                truceTime -= Time.Day;
            }
            while (relativeEndTime > truceTime) {
                for (long time = truceTime; time <= truceTime + Time.Day / 2; time += AllianceWarDeclareTimeService.instance.unit) {
                    if (time >= now && !AllianceWarDeclareTimeService.instance.isValidTimeInThisWeek(time)) {
                        invalids.get(aid).add(time);
                    }
                }
                truceTime += Time.Day;
            }
        }

        // 获取已经存在的战斗
        rowMap = dbTool.getList("select attack_alliance_id, defend_alliance_id, declare_time from " + AlliBattle.EntryTableName + " where (attack_alliance_id in (" + unionStr(attackAllianceId,
                defendAllinaceIdList) + ") and declare_time>" + relativeStartTime + ") or (defend_alliance_id in (" + unionStr(attackAllianceId, defendAllinaceIdList) + ") and declare_time>"
                + relativeStartTime + ")", new Object[] {});
        for (Map row : rowMap) {
            long attack_alliance_id = ((Number) row.get("attack_alliance_id")).longValue();
            long defend_alliance_id = ((Number) row.get("defend_alliance_id")).longValue();
            long declare_time = ((Number) row.get("declare_time")).longValue();
            for (long time = declare_time - Time.Hour; time < declare_time + GlobalConf.instance.getFinishAlliBattleTime() * Time.Minute
                    + Time.Hour; time += AllianceWarDeclareTimeService.instance.unit) {
                if (invalids.containsKey(attack_alliance_id)) {
                    invalids.get(attack_alliance_id).add(time);
                }
                if (invalids.containsKey(defend_alliance_id)) {
                    invalids.get(defend_alliance_id).add(time);
                }
            }
        }

        // 副本开启后一小时不能打盟战
        Map<Long, Set<Long>> raidTimeMap = Maps.newHashMap();
        raidTimeMap.put(attackAllianceId, new HashSet<Long>());
        for (long defId : defendAllinaceIdList) {
            raidTimeMap.put(defId, new HashSet<Long>());
        }
        rowMap = dbTool.getList("select left_alliance_id,start_time from " + GlobalBattleFieldWar.EntryTableName + " where war_type=" + AlliBattleSyncType.raid.id() + " and left_alliance_id in ("
                + unionStr(attackAllianceId, defendAllinaceIdList) + ") and start_time>=" + relativeStartTime, new Object[] {});
        for (Map row : rowMap) {
            long aid = ((Number) row.get("left_alliance_id")).longValue();
            long start_time = ((Number) row.get("start_time")).longValue();
            raidTimeMap.get(aid).add(start_time);
        }

        // 当前周期内战斗情况
        List<AlliBattleSnap> alliBattleSnaps = Lists.newArrayList();
        rowMap = dbTool.getList("select attack_alliance_id,defend_alliance_id,week_start from " + AlliBattle.EntryTableName + " where (attack_alliance_id=" + attackAllianceId + " and week_start in ("
                + GameUtility.convertListToString(weekStarts) + ")) or (defend_alliance_id in (" + GameUtility.convertListToString(defendAllinaceIdList) + ") and  week_start in (" + GameUtility
                        .convertListToString(weekStarts) + "))", new Object[] {});
        for (Map row : rowMap) {
            long attack_alliance_id = ((Number) row.get("attack_alliance_id")).longValue();
            long defend_alliance_id = ((Number) row.get("defend_alliance_id")).longValue();
            long week_start = ((Number) row.get("week_start")).longValue();
            alliBattleSnaps.add(new AlliBattleSnap(attack_alliance_id, defend_alliance_id, week_start));
        }

        Map<Long, Set<Long>> ret = Maps.newHashMap();
        for (long time : specifyWarTime) {
            if (invalids.get(attackAllianceId).contains(time) || invalids.get(attackAllianceId).contains(time + AllianceWarDeclareTimeService.instance.unit))
                continue;
            if (specifyWarTime.contains(time + AllianceWarDeclareTimeService.instance.unit)) {
                long startOfWeek = Time.startOfWeek(time);
                Map<Long, Integer> defenderTimes = Maps.newHashMap();
                for (long t : defendAllinaceIdList) {
                    defenderTimes.put(t, 0);
                }
                int attackTimes = 0;
                for (AlliBattleSnap row : alliBattleSnaps) {
                    if (row.getWeekStart() != startOfWeek)
                        continue;
                    if (row.getAttackAllianceId() == attackAllianceId) {
                        attackTimes += 1;
                    }
                    for (long t : defendAllinaceIdList) {
                        if (row.getDefendAllianceId() == t) {
                            defenderTimes.put(t, defenderTimes.get(t) + 1);
                        }
                    }
                }
                if (attackTimes >= GlobalConf.instance.getMaxAlliBattleTimes())
                    continue;

                if (!isValidWithRaid(attackAllianceId, time, raidTimeMap))
                    continue;
                for (long t : defenderTimes.keySet()) {
                    if (invalids.get(t).contains(time) || invalids.get(t).contains(time + AllianceWarDeclareTimeService.instance.unit))
                        continue;
                    if (defenderTimes.get(t) >= GlobalConf.instance.getMaxAlliBattleTimes()) {
                        continue;
                    }
                    if (!isValidWithRaid(t, time, raidTimeMap))
                        continue;
                    if (ret.containsKey(t)) {
                        ret.get(t).add(time);
                    } else {
                        Set<Long> sets = Sets.newHashSet();
                        sets.add(time);
                        ret.put(t, sets);
                    }
                }
            }
        }

        Map<Long, Long> warTimeMap = Maps.newHashMap();
        for (long aid : ret.keySet()) {
            if (ret.get(aid).size() > 0 && warTimeMap.size() < 6) {
                warTimeMap.put(aid, AllianceWarDeclareTimeService.instance.randomWarTime(ret.get(aid)));
            }
        }

        if (warTimeMap.size() > 0) {
            List<CrossAlliance> cas = dbTool.queryList("select * from " + CrossAlliance.EntryTableName + " where id in (" + GameUtility.convertListToString(warTimeMap.keySet()) + ")",
                    CrossAlliance.class, new Object[] {});
            for (CrossAlliance ca : cas) {
                if (warTimeMap.containsKey(ca.getId())) {
                    long dt = warTimeMap.get(ca.getId());

                    ViewAlliance view = new ViewAlliance();
                    view.serverId = ca.getServerId();
                    view.id = ca.getId();
                    view.name = ca.getName();
                    view.shortName = ca.getShortName();
                    view.flag = ca.getAllianceCustomFlagStr();
                    view.power = ca.getPower();
                    view.memberCount = ca.getMemberCount();
                    view.crossWarScore = CrossRankManager.instance.getGlobalScore(ca.getId());
                    view.crossWarRank = CrossRankManager.instance.getGlobalRank(ca.getId());
                    view.crossWarTime = (int) (dt / 1000);
                    views.add(view);
                }
            }
            Collections.sort(views, new Comparator<ViewAlliance>() {
                @Override
                public int compare(ViewAlliance o1, ViewAlliance o2) {
                    if (o1.crossWarTime.intValue() == o2.crossWarTime.intValue())
                        return Long.compare(o1.id, o2.id);
                    return Integer.compare(o1.crossWarTime, o2.crossWarTime);
                }
            });
        }
        return views;
    }

    private static boolean isValidWithRaid(long allianceId, long time, Map<Long, Set<Long>> raidTimes) {
        for (long startTime : raidTimes.get(allianceId)) {
            if (startTime <= time && startTime + Time.Hour >= time) {
                return false;
            }
        }
        return true;
    }

    private static String unionStr(long id, List<Long> list) {
        Set<Long> set = Sets.newHashSet();
        set.add(id);
        set.addAll(list);
        return GameUtility.convertListToString(set);
    }

    private static class AlliBattleSnap {
        private long attackAllianceId;
        private long defendAllianceId;
        private long weekStart;

        public AlliBattleSnap(long attackAllianceId, long defendAllianceId, long weekStart) {
            this.attackAllianceId = attackAllianceId;
            this.defendAllianceId = defendAllianceId;
            this.weekStart = weekStart;
        }

        public long getAttackAllianceId() {
            return attackAllianceId;
        }

        public long getDefendAllianceId() {
            return defendAllianceId;
        }

        public long getWeekStart() {
            return weekStart;
        }

    }

}
