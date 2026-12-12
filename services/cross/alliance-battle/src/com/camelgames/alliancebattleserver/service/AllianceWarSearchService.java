package com.camelgames.alliancebattleserver.service;

import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.alliancebattleserver.rank.CrossRankManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class AllianceWarSearchService {

    public long unit = Time.Hour / 2;
    public int topN = 10;

    private JdbcDBTool getReadDbTool() {
        return (JdbcDBTool) ApplicationBeanFactory.getBean("readDbTool");
    }
    
    Map<Long, CrossAllianceExt> alliExtMap = Maps.newConcurrentMap();
    List<AlliBattle> alliBattleList = Lists.newArrayList();
    List<GlobalBattleFieldWar> raidBattleList = Lists.newArrayList();
    
    public List<ViewAlliance> searchAlliance(long atkAllianceId, List<CrossAlliance> defAlliances) {
        JdbcDBTool dbTool = this.getReadDbTool();
        List<Long> allAllianceIds = Lists.newArrayList(atkAllianceId);
        for (CrossAlliance ca : defAlliances) {
            allAllianceIds.add(ca.getId());
        }
        
        List<CrossAllianceExt> exts = dbTool.queryList("select * from " + CrossAllianceExt.EntryTableName + " where id in (" + GameUtility.convertListToString(allAllianceIds) + ")",
                CrossAllianceExt.class, new Object[] {});
        for (CrossAllianceExt ext : exts) {
            alliExtMap.put(ext.getId(), ext);
        }

        alliBattleList = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where attack_alliance_id in (" + GameUtility.convertListToString(allAllianceIds)
                + ") or defend_alliance_id in (" + GameUtility.convertListToString(allAllianceIds) + ")", AlliBattle.class, new Object[] {});
        
        raidBattleList = dbTool.queryList("select * from " + GlobalBattleFieldWar.EntryTableName + " where war_type=" + AlliBattleSyncType.raid.id() + " and left_alliance_id in (" + GameUtility
                .convertListToString(allAllianceIds) + ")", GlobalBattleFieldWar.class, new Object[] {});

        List<ViewAlliance> views = Lists.newArrayList();
        for (CrossAlliance ca : defAlliances) {
            long defAllianceId = ca.getId();
            long declareTime = this.getDeclareTime(atkAllianceId, defAllianceId);
            
            if (declareTime > AlliBattle.DefaultDeclareTime) {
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
                view.crossWarTime = (int) (declareTime / 1000);
                views.add(view);
            }
        }
        return views;
    }

    /**
     * 查询两个联盟可宣时间的任意值, 周二，周六除外
     */
    public long getDeclareTime(long allianceIdA, long allianceIdB) {
        long now = Time.nowLong();

        long relativeStartTime = Time.startOfWeek(now) - Time.Week;
        long relativeEndTime = Time.startOfWeek(now) + Time.Week * getRelativeEndWeek(allianceIdA, now);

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
            boolean v = !a.contains(time) && !b.contains(time) && !a.contains(time + unit) && !b.contains(time + unit) && defendTimesMap.get(startOfWeek) && attackTimesMap.get(startOfWeek)
                    && isValidBattleTimeRead(allianceIdA, allianceIdB, time);
            if (v)
                valid.add(time);
        }

        return randomWarTime(valid);
    }

    private int findDefendTimes(long defendAllianceId, long weekStart) {
        int times = 0;
        for (AlliBattle battle : alliBattleList) {
            if (battle.getDefendAllianceId() == defendAllianceId && battle.getWeekStart() == weekStart)
                times += 1;
        }
        return times;
    }

    private int findAttackTimes(long attackAllianceId, long weekStart) {
        int times = 0;
        for (AlliBattle battle : alliBattleList) {
            if (battle.getAttackAllianceId() == attackAllianceId && battle.getWeekStart() == weekStart)
                times += 1;
        }
        return times;
    }

    private boolean isValidBattleTimeRead(long allianceIdA, long allianceIdB, long battleStartTime) {
        for (GlobalBattleFieldWar l : this.raidBattleList) {
            if (l.getLeftAllianceId() == allianceIdA || l.getLeftAllianceId() == allianceIdB) {
                if (l.getStartTime() <= battleStartTime && l.getStartTime() + Time.Hour >= battleStartTime)
                    return false;
            }
        }
        return true;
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
                defendTimesMap.put(startOfWeek, AllianceWarDeclareService.instance.findDefendTimes(allianceIdB, startOfWeek) < GlobalConf.instance.getMaxAlliBattleTimes());
            }
            if (!attackTimesMap.containsKey(startOfWeek)) {
                attackTimesMap.put(startOfWeek, AllianceWarDeclareService.instance.findAttackTimes(allianceIdA, startOfWeek) < GlobalConf.instance.getMaxAlliBattleTimes());
            }

            boolean v = specify.contains(time) && !a.contains(time) && !b.contains(time) && specify.contains(time + unit) && !a.contains(time + unit) && !b.contains(time + unit) && defendTimesMap.get(
                    startOfWeek) && attackTimesMap.get(startOfWeek) && AllianceBattleTimeChecker.isValidBattleTime(allianceIdA, allianceIdB, time);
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

    private CrossAllianceExt findCrossAllianceExt(long allianceId) {
//        return this.getReadDbTool().get(CrossAllianceExt.class, allianceId);
        return this.alliExtMap.get(allianceId);
    }

    private Set<Long> invalids(long allianceId, long relativeStartTime, long relativeEndTime) {
        long now = Time.nowLong();
        Set<Long> invalids = Sets.newHashSet();

        CrossAllianceExt ext = findCrossAllianceExt(allianceId);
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

        for (AlliBattle declare : this.alliBattleList) {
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
