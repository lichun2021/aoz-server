package com.camelgames.doomsdayserver.spacewar;

import java.util.Calendar;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.tools.Time;

public class SpaceWarTimeManager {

    public static long BattleTimeZero = 0L;

    public static long getLoopInterval() {
        return Time.Week * GlobalConf.instance.getStWarIntervalWeek();
    }

    public static long monday(long time) {
        return CrossKingdomWarTimeManager.monday(time);
    }

    public static long sunday(long time) {
        return monday(time) + 6 * Time.Day;
    }

    public static long getMatchStartTime(long time) {
        return monday(time) + (GlobalConf.instance.getStWarPrepareStartTime() - 1) * Time.Day;
    }

    public static long getMatchEndTime(long time) {
        return monday(time) + GlobalConf.instance.getStWarPrepareStartTime() * Time.Day;
    }

    public static long getInitLoopStartTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2017, 6, 19, 0, 0, 0);
        calendar.set(14, 0);
        return CrossKingdomWarTimeManager.monday(calendar.getTimeInMillis());
    }

    public static long getCurrentLoopStartTime(long now) {
        long initTime = getInitLoopStartTime();
        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            long begin = i * getLoopInterval() + initTime;
            long end = (i + 1) * getLoopInterval() + initTime;
            if (begin <= now && now < end) {
                return begin;
            }
        }
        return initTime;
    }

}
