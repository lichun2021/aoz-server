package com.camelgames.doomsdayserver.antibot;

import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import com.camelgames.Assertion;

public class Time {

    public static long Day = TimeUnit.DAYS.toMillis(1);
    public static long Hour = TimeUnit.HOURS.toMillis(1);
    public static long Minute = TimeUnit.MINUTES.toMillis(1);
    public static long Second = TimeUnit.SECONDS.toMillis(1);

    public static int timeScale = 0;
    public static long jvmStartTime = 0;

    public static final int DailyTime = 24 * 60 * 60; // After 24 hours, refresh
                                                      // daily tasks

    public static long getLongFromDayHourArray(int[] time) {
        Assertion.isTrue(time.length == 2, "函数只支持 {天,小时}数组");
        return (time[0] * 24 + time[1]) * Time.Hour;
    }

    public static int nowInt() {
        return (int) (nowLong() / Second);
    }

    public static long nowLong() {
        if (timeScale == 0) {
            String timeScaleStr = System.getProperty("time_scale");
            if (timeScaleStr == null) {
                timeScale = 1;
            } else {
                timeScale = Integer.parseInt(timeScaleStr);
            }
        }
        if (jvmStartTime == 0) {
            String jvmStartTimeStr = System.getProperty("jvm_start_time");
            if (jvmStartTimeStr != null) {
                jvmStartTime = Long.parseLong(jvmStartTimeStr);
            }
        }
        if (timeScale == 1 || jvmStartTime == 0) {
            return System.currentTimeMillis();
        } else {
            return jvmStartTime + (System.currentTimeMillis() - jvmStartTime) * timeScale;
        }
    }

    public static int getHoursToNow(long previousTime) {
        return (int) ((nowLong() - previousTime) / (1000 * 60 * 60));
    }

    public static int getMinutesToNow(long previousTime) {
        return (int) ((nowLong() - previousTime) / (1000 * 60));
    }

    public static int getSecondsToNow(long previousTime) {
        return (int) ((nowLong() - previousTime) / 1000);
    }

    public static int getCurrentWeekIndex() {
        return (int) ((nowLong() + 4 * 24 * 1000 * 3600) / (1000 * 60 * 60 * 24 * 7));
    }

    /**
     * 每周日凌晨0点,格林威治时间是周4 ;1:如果客户端时区 大于 服务器时区 则提前更新;2:如果客户端时区 小于 服务器时区 则延后更新
     * 
     * @param timeZone
     * @return
     */
    public static int getCurrentWeekIndexWithTimeZone(int timeZone) {
        long now = nowLong();
        int serverTimeZone = TimeZone.getDefault().getRawOffset() / (3600 * 1000);
        if (timeZone == 0) {
            // 国际服使用格林威治凌晨0点
            return (int) ((nowLong() + 4 * 24 * 1000 * 3600) / (1000 * 60 * 60 * 24 * 7));
        }
        int diffTimeZone = 0;
        if (timeZone != serverTimeZone) {
            diffTimeZone = timeZone < 0 ? 24 + timeZone : timeZone;
        } else {
            // 按照服务器时区调整一周的起止点
            diffTimeZone = serverTimeZone < 0 ? 24 + serverTimeZone : serverTimeZone;
        }
        now = now + diffTimeZone * 3600 * 1000;
        return (int) ((now + 4 * 24 * 1000 * 3600) / (1000L * 60 * 60 * 24 * 7));
    }

}
