package com.camelgames.crosskingdomwarserver.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 周一0:00作为一个周期开始的第一天,特别重要
 */
public class CrossKingdomWarDeclareService {

    /**
     * 判断两个服务器是否可以宣战, delcare_time是6:00，12:00，18:00，24:00时间点中的一个
     */
    public static void checkWarTimeValidIn2Svr(int atkSvrId, int defSvrId, long declareTime) {
        CrossKingdomServerExt atkSvrExt = CrossKingdomServerService.instance.findServerExt(atkSvrId);
        Assertion.isTrue(atkSvrExt.isOpenCrossWar(), RPCErrorType.ErrorDataError, "");

        CrossKingdomServerExt defSvrExt = CrossKingdomServerService.instance.findServerExt(defSvrId);
        Assertion.isTrue(defSvrExt.isOpenCrossWar(), RPCErrorType.ErrorDataError, "");

        long loopBegin = CrossKingdomWarTimeManager.findNearestLoopStartTime(declareTime);
        long monday = CrossKingdomWarTimeManager.monday(declareTime);
        Assertion.isTrue(isLoopValid(atkSvrId, defSvrId, loopBegin) && isWeekValid(atkSvrId, defSvrId, monday), RPCErrorType.ErrorDataError, "");
    }

    public static long getWarTimeIn2Svr(int atkSvrId, int defSvrId) {
        CrossKingdomServer atkSvr = CrossKingdomServerService.instance.findServer(atkSvrId);
        CrossKingdomServerExt atkSvrExt = CrossKingdomServerService.instance.findServerExt(atkSvrId);
        CrossKingdomServer defSvr = CrossKingdomServerService.instance.findServer(defSvrId);
        CrossKingdomServerExt defSvrExt = CrossKingdomServerService.instance.findServerExt(defSvrId);
        if (atkSvr != null && atkSvrExt != null && atkSvrExt.isOpenCrossWar() && defSvr != null && defSvrExt != null && defSvrExt.isOpenCrossWar()) {
            long loopBegin = CrossKingdomWarTimeManager.findNearestLoopStartTime(Time.nowLong());
            if (isLoopValid(atkSvrId, defSvrId, loopBegin)) {
                for (int i = 0; i < 2; i++) {
                    long monday = loopBegin + Time.Week * i;
                    if (isWeekValid(atkSvrId, defSvrId, monday)) {
                        long battleTime = calcWarTime(atkSvr, defSvr, monday);
                        if (battleTime >= Time.nowLong() && battleTime > CrossKingdomWarTimeManager.BattleTimeZero) {
                            return battleTime;
                        }
                    }
                }
            }
        }
        return CrossKingdomWarTimeManager.BattleTimeZero;
    }

    /**
     * 宣战时确定战斗时间，分为以下几种情况： 若本周双方尚未有远征战斗安排，则安排在本周六；
     * 若本周双方已有远征战斗安排，则安排在本循环周期内，双方尚无远征安排的下一个周六；
     * 若本周期内无法安排，则宣战失败，提示：本周期内远征战斗已经排满，无法宣战。 周六的战斗时间选择算法如下：
     * 读取参战双方的盟战休战设置,取2者休战期的并集[X,Y]，取其中心点T=(X+Y)/2；
     * 将4个候选时间点（4:00，10:00，16:00，22:00），按照跟T的间隔进行排序； 选择距离T最远的时间点A，作为战斗开始时间。
     * 
     * 新匹配算法: 4:00, 10:00, 16:00, 20:00 每个时间点初始权重是2； 对于时间点4:00,
     * 如果在联盟的休战时间段内，权重-1，不在就+1； 把这些时间点按照权重分组，并从高到低随机，可以不
     */
    private static long calcWarTime(CrossKingdomServer atkSvr, CrossKingdomServer defSvr, long weekStart) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("crossDbTool");
        CrossAllianceExt atkExt = dbTool.get(CrossAllianceExt.class, atkSvr.getKingdomAllianceId());
        CrossAllianceExt defExt = dbTool.get(CrossAllianceExt.class, defSvr.getKingdomAllianceId());
        long truceStart = weekStart + Time.Day * 5;

        Map<Long, Integer> timeProbMap = Maps.newHashMap();
        List<Long> battleTimes = Lists.newArrayList(truceStart + 4 * Time.Hour, truceStart + 10 * Time.Hour, truceStart + 16 * Time.Hour, truceStart + 20 * Time.Hour);
        for (long t : battleTimes) {
            int prob = 2;
            prob += ((atkExt != null && atkExt.getStartTruceLong() > 0 && truceStart + atkExt.miliSecTruceOfDay() <= t && t <= truceStart + atkExt.miliSecTruceOfDay() + Time.Hour * 12) ? -1 : 1);
            prob += ((defExt != null && defExt.getStartTruceLong() > 0 && truceStart + defExt.miliSecTruceOfDay() <= t && t <= truceStart + defExt.miliSecTruceOfDay() + Time.Hour * 12) ? -1 : 1);
            timeProbMap.put(t, prob);
        }

        long time = 0;
        for (int prob = 4; prob >= 0; prob--) {
            RandomElementFactory<Long> rdm = new RandomElementFactory<Long>();
            for (Entry<Long, Integer> ent : timeProbMap.entrySet()) {
                if (prob == ent.getValue()) {
                    rdm.add(ent.getKey(), 100);
                }
            }
            if (!rdm.isEmpty() && time == 0) {
                time = rdm.get();
            }
        }
        return time;
    }

    public static long max(Collection<Long> list) {
        long max = Long.MIN_VALUE;
        for (long temp : list)
            max = Math.max(temp, max);
        return max;
    }

    public static long min(Collection<Long> list) {
        long min = Long.MAX_VALUE;
        for (long temp : list)
            min = Math.min(temp, min);
        return min;
    }

    /**
     * 跨服网站每周期进攻方最多打一场，防守一场
     */
    private static boolean isLoopValid(int atkSvrId, int defSvrId, long loopBegin) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        return dbTool.getJdbcTemplate().queryForInt("select count(1) from " + CrossKingdomWar.EntryTableName + " where (attack_server_id=? and loop_start=?) or (defend_server_id=? and loop_start=?)",
                new Object[] { atkSvrId, loopBegin, defSvrId, loopBegin }) == 0;
    }

    /**
     * 判断跨服王战双方在本周都没有战斗
     */
    private static boolean isWeekValid(int atkSvrId, int defSvrId, long monday) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        return dbTool.getJdbcTemplate().queryForInt("select count(1) from " + CrossKingdomWar.EntryTableName
                + " where (attack_server_id=? and week_start=?) or (defend_server_id=? and week_start=?) or (attack_server_id=? and week_start=?) or (defend_server_id=? and week_start=?)",
                new Object[] { atkSvrId, monday, atkSvrId, monday, defSvrId, monday, defSvrId, monday }) == 0;
    }

}
