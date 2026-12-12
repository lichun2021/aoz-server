package com.camelgames.alliancebattleserver.service;

import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.alliancebattleserver.rank.CrossRankManager;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleMatchFlag;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AllianceWarDeclareTimeService2 {

    public long unit = Time.Hour / 2;
    public int topN = 10;

    private List<Long> allAllianceIdList = Lists.newArrayList();

    public List<ViewAlliance> refreshAlliance(int attackServerId, long attackAllianceId, long battleTime) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("readDbTool");
        List<ViewAlliance> list = Lists.newArrayList();
        List<Integer> lessThan120DayServerList = AllianceWarService.instance.getLessThan120DayServerList();
        if (lessThan120DayServerList.contains(attackServerId)) {
            List<Long> defendAllinaceIdList = getLessThen120AllianceIds(attackAllianceId);
            list = refreshAlliance(attackAllianceId, battleTime, defendAllinaceIdList);
        } else {
            List<Long> defendAllinaceIdList = Lists.newArrayList();
            List<Long> orderIdList = CrossRankManager.instance.getAllRanksBySort(attackAllianceId);
            if (orderIdList.size() > 0) {
                List<Map> rows = dbTool.getList("select id, server_id from " + CrossAlliance.EntryTableName + " where id in (" + GameUtility.convertListToString(orderIdList) + ")", new Object[] {});
                for (Map row : rows) {
                    long defAlliId = ((Number) row.get("id")).longValue();
                    int defSvrId = ((Number) row.get("server_id")).intValue();
                    if (lessThan120DayServerList.contains(defSvrId)) {
                        continue;
                    }
                    defendAllinaceIdList.add(defAlliId);
                }
            }
            list = refreshAlliance(attackAllianceId, battleTime, defendAllinaceIdList);
        }
        if (list.isEmpty()) {
            List<Long> defendAllinaceIdList = CrossRankManager.instance.getAllRanksBySort(attackAllianceId);
            list = refreshAlliance(attackAllianceId, battleTime, defendAllinaceIdList);
        }
        return list;
    }

    public List<Long> getLessThen120AllianceIds(long attackAllianceId) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("readDbTool");

        CrossAlliance atkAlli = dbTool.get(CrossAlliance.class, attackAllianceId);
        CrossAllianceExt atkAlliExt = dbTool.get(CrossAllianceExt.class, attackAllianceId);
        int atkCount = atkAlliExt.getFighterCount() == 0 ? atkAlli.getMemberCount() / 2 : atkAlliExt.getFighterCount();

        int fightMin = atkCount - GlobalConf.instance.getAlliBattleMatchFighterN();
        int fightMax = atkCount + GlobalConf.instance.getAlliBattleMatchFighterM();
        long powerMin = (long) (atkAlli.getPower() * GlobalConf.instance.getAlliBattleMatchPowerA());
        long powerMax = (long) (atkAlli.getPower() * GlobalConf.instance.getAlliBattleMatchPowerB());

        List<Integer> serverIds = dbTool.getJdbcTemplate().queryForList("select server_id from " + AlliBattleMatchFlag.EntryTableName + " where match_type=0", Long.class);
        List<Long> defAlliIds = Lists.newArrayList();
        List<Map> rows = dbTool.getList("select ca.id, ca.server_id as sid, ca.power as p, ca.member_count as mc, cae.fighter_count as fc from " + CrossAlliance.EntryTableName + " ca, "
                + CrossAllianceExt.EntryTableName + " cae where server_id in (" + GameUtility.convertListToString(serverIds) + ") and ca.id=cae.id", new Object[] {});
        for (Map row : rows) {
            long allianceId = ((Number) row.get("id")).longValue();
            long power = ((Number) row.get("p")).longValue();
            int memberCount = ((Number) row.get("mc")).intValue();
            int fightCount = ((Number) row.get("fc")).intValue();
            int defCount = fightCount > 0 ? fightCount : memberCount / 2;
            if (powerMin <= power && power <= powerMax && fightMin <= defCount && defCount <= fightMax) {
                defAlliIds.add(allianceId);
            }
        }
        defAlliIds.remove(attackAllianceId);
        return defAlliIds;
    }

    private List<ViewAlliance> refreshAlliance(long attackAllianceId, long battleTime, List<Long> defendAllinaceIdList) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("readDbTool");
        List<ViewAlliance> list = Lists.newArrayList();
        if (defendAllinaceIdList.size() > 0) {
            defendAllinaceIdList = dbTool.getJdbcTemplate().queryForList("select id from " + CrossAlliance.EntryTableName + " where id in (" + GameUtility.convertListToString(defendAllinaceIdList)
                    + ") and demolish=0 and dismiss=0 and power>=" + GlobalConf.instance.getCrossWarMinAlliancePower(), Long.class);
        }
        if (defendAllinaceIdList.size() == 0)
            return list;

        this.allAllianceIdList.add(attackAllianceId);
        this.allAllianceIdList.addAll(defendAllinaceIdList);

        List<CrossAllianceExt> exts = dbTool.queryList("select * from " + CrossAllianceExt.EntryTableName + " where id in (" + GameUtility.convertListToString(this.allAllianceIdList) + ")",
                CrossAllianceExt.class, new Object[] {});
        for (CrossAllianceExt ext : exts) {
            alliExtMap.put(ext.getId(), ext);
        }

        alliBattleList = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where attack_alliance_id in (" + GameUtility.convertListToString(this.allAllianceIdList)
                + ") or defend_alliance_id in (" + GameUtility.convertListToString(this.allAllianceIdList) + ")", AlliBattle.class, new Object[] {});

        raidBattleList = dbTool.queryList("select * from " + GlobalBattleFieldWar.EntryTableName + " where war_type=" + AlliBattleSyncType.raid.id() + " and left_alliance_id in (" + GameUtility
                .convertListToString(this.allAllianceIdList) + ")", GlobalBattleFieldWar.class, new Object[] {});

        Map<Long, Long> warTimeMap = Maps.newHashMap();
        for (long defAlli : defendAllinaceIdList) {
            long warTime = getDeclareTimeBySpetifyHour(attackAllianceId, defAlli, battleTime);
            if (warTime > 0 && warTimeMap.size() < 6) {
                warTimeMap.put(defAlli, warTime);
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
                    list.add(view);
                }
            }
            Collections.sort(list, new Comparator<ViewAlliance>() {
                @Override
                public int compare(ViewAlliance o1, ViewAlliance o2) {
                    if (o1.crossWarTime.intValue() == o2.crossWarTime.intValue())
                        return Long.compare(o1.id, o2.id);
                    return Integer.compare(o1.crossWarTime, o2.crossWarTime);
                }
            });
        }

        return list;
    }

    /**
     * 查询两个联盟在指定小时段内可宣战的时间, 周二，周六除外
     */
    public long getDeclareTimeBySpetifyHour(long allianceIdA, long allianceIdB, long specityTime) {
        long now = Time.nowLong();

        long relativeStartTime = Time.startOfWeek(now) - Time.Week;
        long relativeEndTime = Time.startOfWeek(now) + Time.Week * getRelativeEndWeek(allianceIdA, now);

        Set<Long> specify = Sets.newHashSet();

        int offsetDays = (int) ((relativeStartTime - specityTime) / Time.Day);
        if (offsetDays > 0) {
            specityTime += offsetDays * Time.Day;
        }
        while (specityTime > relativeStartTime) {
            specityTime -= Time.Day;
        }
        while (specityTime < relativeEndTime) {
            for (long time = specityTime; time < specityTime + unit * 5; time += unit) {
                if (time >= now) {
                    specify.add(time);
                }
            }
            specityTime += Time.Day;
        }

        Set<Long> a = invalids(allianceIdA, relativeStartTime, relativeEndTime);
        Set<Long> b = invalids(allianceIdB, relativeStartTime, relativeEndTime);

        Map<Long, Boolean> attackTimesMap = Maps.newHashMap();
        Map<Long, Boolean> defendTimesMap = Maps.newHashMap();

        Set<Long> valid = Sets.newHashSet();
        for (long time = relativeStartTime; time < relativeEndTime; time += unit) {
            if (time <= now || !isValidTimeInThisWeek(time))
                continue;
            if (valid.size() >= topN)
                break;

            long startOfWeek = Time.startOfWeek(time);
            if (!defendTimesMap.containsKey(startOfWeek)) {
                defendTimesMap.put(startOfWeek, findDefendTimes(allianceIdB, startOfWeek) < GlobalConf.instance.getMaxAlliBattleTimes());
            }
            if (!attackTimesMap.containsKey(startOfWeek)) {
                attackTimesMap.put(startOfWeek, findAttackTimes(allianceIdA, startOfWeek) < GlobalConf.instance.getMaxAlliBattleTimes());
            }

//            boolean v = specify.contains(time) && !a.contains(time) && !b.contains(time) && specify.contains(time + unit) && !a.contains(time + unit) && !b.contains(time + unit) && defendTimesMap.get(
//                    startOfWeek) && attackTimesMap.get(startOfWeek) && noRaid(allianceIdA, allianceIdB, time);
//            
            boolean v = specify.contains(time) && !a.contains(time) && !b.contains(time) && specify.contains(time + unit) && !a.contains(time + unit) && !b.contains(time + unit) && !a.contains(time
                    + unit * 2) && !b.contains(time + unit * 2) && defendTimesMap.get(startOfWeek) && attackTimesMap.get(startOfWeek) && noRaid(allianceIdA, allianceIdB, time);
            if (v)
                valid.add(time);
        }

        return randomWarTime(valid);
    }

    public long randomWarTime(Set<Long> validTimes) {
        RandomElementFactory<Long> factory = new RandomElementFactory<Long>();
        for (long t : validTimes) {
            if (Time.isSameWeek(t, Time.startOfWeek(Time.nowLong()))) {
                factory.add(t, 100);
            }
        }
        if (factory.isEmpty()) {
            for (long t : validTimes) {
                if (Time.isSameWeek(t, Time.startOfWeek(Time.nowLong() + Time.Week))) {
                    factory.add(t, 100);
                }
            }
        }
        if (factory.isEmpty()) {
            for (long t : validTimes) {
                factory.add(t, 100);
            }
        }
        return factory.isEmpty() ? AlliBattle.DefaultDeclareTime : factory.get();
    }

    Map<Long, CrossAllianceExt> alliExtMap = Maps.newConcurrentMap();
    List<AlliBattle> alliBattleList = Lists.newArrayList();
    List<GlobalBattleFieldWar> raidBattleList = Lists.newArrayList();

    private boolean noRaid(long allianceIdA, long allianceIdB, long battleStartTime) {
        for (GlobalBattleFieldWar l : this.raidBattleList) {
            if (l.getLeftAllianceId() == allianceIdA || l.getLeftAllianceId() == allianceIdB) {
                if (l.getStartTime() <= battleStartTime && l.getStartTime() + Time.Hour >= battleStartTime)
                    return false;
            }
        }
        return true;
    }

    private int findAttackTimes(long attackAllianceId, long weekStart) {
        int times = 0;
        for (AlliBattle battle : alliBattleList) {
            if (battle.getAttackAllianceId() == attackAllianceId && battle.getWeekStart() == weekStart)
                times += 1;
        }
        return times;
    }

    private int findDefendTimes(long defendAllianceId, long weekStart) {
        int times = 0;
        for (AlliBattle battle : alliBattleList) {
            if (battle.getDefendAllianceId() == defendAllianceId && battle.getWeekStart() == weekStart)
                times += 1;
        }
        return times;
    }

    private Set<Long> invalids(long allianceId, long relativeStartTime, long relativeEndTime) {
        long now = Time.nowLong();
        Set<Long> invalids = Sets.newHashSet();

        CrossAllianceExt ext = alliExtMap.get(allianceId);
        if (ext != null && ext.getStartTruce() > 0) {
            long truceTime = ext.getStartTruceLong();

            int offsetDays = (int) ((relativeStartTime - truceTime) / Time.Day);
            if (offsetDays > 0) {
                truceTime += offsetDays * Time.Day;
            }
            while (truceTime > relativeStartTime) {
                truceTime -= Time.Day;
            }
            while (relativeEndTime > truceTime) {
                for (long time = truceTime; time <= truceTime + Time.Day / 2; time += unit) {
                    if (time >= now) {
                        invalids.add(time);
                    }
                }
                truceTime += Time.Day;
            }
        }

        for (AlliBattle declare : alliBattleList) {
            if (declare.getAttackAllianceId() == allianceId || declare.getDefendAllianceId() == allianceId) {
                for (long time = declare.oneHourBeforeWar(); time < declare.oneHourAfterWar(); time += unit) {
                    invalids.add(time);
                }
            }
        }
        return invalids;
    }

    public boolean isValidTimeInThisWeek(long time) {
        int dayOfWeek = Time.calendar(time).get(Calendar.DAY_OF_WEEK);
        return dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.THURSDAY && dayOfWeek != Calendar.TUESDAY;
    }

    public int getRelativeEndWeek(long allianceId, long now) {
        return 3;
    }

}
