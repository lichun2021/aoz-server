package com.camelgames.alliancebattleserver.service;

import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class AllianceWarDeclareTimeService {

    public long unit = Time.Hour / 2;
    public int topN = 10;

    public static AllianceWarDeclareTimeService instance = new AllianceWarDeclareTimeService();

    /**
     * 以上周第一天凌晨零点为时间点, 半个小时为一个单位， 下下周的凌晨零点为结束区间
     */
    public boolean isValidDeclareTime(long attackAllianceId, long defendAllianceId, long declareTime) {
        if (declareTime <= Time.nowLong())
            return false;
        long relativeStartTime = Time.startOfWeek(declareTime) - Time.Week;
        long relativeEndTime = Time.startOfWeek(declareTime) + Time.Week * 4;

        Set<Long> valids = Sets.newHashSet();
        for (long time = declareTime; time < declareTime + unit * 3; time += unit) {
            valids.add(time);
        }

        Set<Long> attackInvalids = invalids(attackAllianceId, relativeStartTime, relativeEndTime);
        Set<Long> defendInvalids = invalids(defendAllianceId, relativeStartTime, relativeEndTime);

        LoggerService.debug("invalids valids :{},attackAllianceId :{}, declares {},  defendAllianceId :{}, declares: {}", valids, attackAllianceId, attackInvalids, defendAllianceId, defendInvalids);
        return Sets.intersection(attackInvalids, valids).size() == 0 && Sets.intersection(defendInvalids, valids).size() == 0;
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
                defendTimesMap.put(startOfWeek, AllianceWarDeclareService.instance.findDefendTimes(allianceIdB, startOfWeek) < GlobalConf.instance.getMaxAlliBattleTimes());
            }
            if (!attackTimesMap.containsKey(startOfWeek)) {
                attackTimesMap.put(startOfWeek, AllianceWarDeclareService.instance.findAttackTimes(allianceIdA, startOfWeek) < GlobalConf.instance.getMaxAlliBattleTimes());
            }
            boolean v = !a.contains(time) && !b.contains(time) && !a.contains(time + unit) && !b.contains(time + unit) && defendTimesMap.get(startOfWeek) && attackTimesMap.get(startOfWeek)
                    && AllianceBattleTimeChecker.isValidBattleTime(allianceIdA, allianceIdB, time);
            if (v)
                valid.add(time);
        }

        return randomWarTime(valid);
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

    private Set<Long> invalids(long allianceId, long relativeStartTime, long relativeEndTime) {
        long now = Time.nowLong();
        Set<Long> invalids = Sets.newHashSet();

        CrossAllianceExt ext = AllianceWarDeclareService.instance.findCrossAllianceExt(allianceId);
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

        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<AlliBattle> declares = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where attack_alliance_id=? or defend_alliance_id=?", AlliBattle.class, new Object[] { allianceId,
                allianceId });
        for (AlliBattle declare : declares) {
            for (long time = declare.oneHourBeforeWar(); time < declare.oneHourAfterWar(); time += unit) {
                invalids.add(time);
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
