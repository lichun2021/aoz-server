package com.camelgames.doomsdayserver.survivalwar;

import com.camelgames.tools.Time;

public class SurvivalWarTimeManager {

    public static boolean isCurWeekWar(long warTime) {
        long curMonday = getCurMonday(warTime);
        long nexMonday = curMonday + Time.Week;
        return curMonday <= Time.nowLong() && Time.nowLong() < nexMonday;
    }

    public static long getCurMonday(long warTime) {
        return Time.mondayOfCurrentWeek(warTime);
    }

}
