package com.camelgames.doomsdayserver.expeditionwar;

import java.util.Calendar;

import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;

public class ExpeditionWarTimeManager {

    public static long getInitLoopStartTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2017, 6, 19, 0, 0, 0);
        calendar.set(14, 0);
        return CrossKingdomWarTimeManager.monday(calendar.getTimeInMillis());
    }

}
