package com.camelgames.doomsdayserver.raid;

import java.util.concurrent.ConcurrentMap;

import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class AlliRaidOpenManager {

    private static ConcurrentMap<Long, Long> lastOpenTimeMap = Maps.newConcurrentMap();

    public static synchronized boolean isOpenRaidBusy(long allianceId) {
        boolean valid = false;
        long now = Time.nowLong();
        if (lastOpenTimeMap.containsKey(allianceId)) {
            long lastOpenTime = lastOpenTimeMap.get(allianceId);
            if (now - lastOpenTime >= Time.Minute) {
                lastOpenTimeMap.put(allianceId, now);
            } else {
                valid = true;
            }
        } else {
            lastOpenTimeMap.put(allianceId, now);
        }
        return valid;
    }

}
