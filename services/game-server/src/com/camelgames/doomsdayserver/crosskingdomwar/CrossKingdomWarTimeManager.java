package com.camelgames.doomsdayserver.crosskingdomwar;

import java.util.Calendar;

import com.camelgames.tools.Time;

public class CrossKingdomWarTimeManager {

    public static long monday(long time) {
        long newTime = time;
        int dayOfWeek = Time.calendar(time).get(Calendar.DAY_OF_WEEK);
        if (dayOfWeek == Calendar.SUNDAY) {
            newTime -= Time.Day;
        }
        return Time.startOfWeek(newTime) + Time.Day;
    }

    public static long friday(long time) {
        return monday(time) + 4 * Time.Day;
    }

    public static long getInitLoopStartTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2017, 1, 9, 0, 0, 0);
        calendar.set(14, 0);
        return CrossKingdomWarTimeManager.monday(calendar.getTimeInMillis());
    }

    public static long LoopInterval = 3 * Time.Week;
    public static long BattleTimeZero = 0L;

    public static long getCurrentLoopStartTime(long now) {
        long initTime = getInitLoopStartTime();

        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            long begin = i * LoopInterval + initTime;
            long end = (i + 1) * LoopInterval + initTime;
            if (begin <= now && now < end)
                return begin;
        }
        return initTime;
    }

    /**
     * 周一作为第一天
     */
    public static long findNearestLoopStartTime(long time) {
        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            long start = getInitLoopStartTime() + i * LoopInterval;
            long end = start + LoopInterval;
            if (start <= time && time < end) { // 注意左闭右开区间
                return start;
            }
        }
        return 0;
    }

    public static long loopIndex(long time) {
        long loopBegin = CrossKingdomWarTimeManager.findNearestLoopStartTime(time);
        long monday = CrossKingdomWarTimeManager.monday(time);
        for (int i = 0; i < 3; i++) {
            if (loopBegin + Time.Week * i == monday)
                return i + 1;
        }
        return 1;
    }

}
