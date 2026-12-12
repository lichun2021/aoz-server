package com.camelgames.crosskingdomwarserver.service;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
//import com.ibm.icu.util.Calendar;

public class CrossKingdomWarDeclareServiceTest {

    public static void main(String[] args) {
        for (int x = 0; x < 24; x++) {
            for (int y = 0; y < 24; y++) {
                calcWarTime(x, y);
            }
        }
    }

    private static long calcWarTime(long atkExtTruceTime, long defExtTruceTime) {
        atkExtTruceTime *= Time.Hour;
        defExtTruceTime *= Time.Hour;

        long truceStart = Time.mondayOfWeek(Time.nowLong()) + Time.Day * 5;

        Map<Long, Integer> timeProbMap = Maps.newHashMap();
        List<Long> battleTimes = Lists.newArrayList(truceStart + 4 * Time.Hour, truceStart + 10 * Time.Hour, truceStart + 16 * Time.Hour, truceStart + 20 * Time.Hour);
        for (long t : battleTimes) {
            int prob = 2;
            prob += ((truceStart + atkExtTruceTime <= t && t <= truceStart + atkExtTruceTime + Time.Hour * 12) ? -1 : 1);
            prob += ((truceStart + defExtTruceTime <= t && t <= truceStart + defExtTruceTime + Time.Hour * 12) ? -1 : 1);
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

//        System.out.println((atkExtTruceTime / Time.Hour) + "\t" + (defExtTruceTime / Time.Hour) + "\t" + Time.calendar(time).get(Calendar.HOUR_OF_DAY));
        return time;
    }

}
