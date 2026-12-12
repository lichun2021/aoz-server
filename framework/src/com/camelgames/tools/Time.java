package com.camelgames.tools;

import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public class Time {

    public static long Week = 7 * TimeUnit.DAYS.toMillis(1);
    public static long Day = TimeUnit.DAYS.toMillis(1);
    public static long Hour = TimeUnit.HOURS.toMillis(1);
    public static long Minute = TimeUnit.MINUTES.toMillis(1);
    public static long Second = TimeUnit.SECONDS.toMillis(1);

    public static int timeScale = 0;
    public static long jvmStartTime = 0;

    public static final int DailyTime = 24 * 60 * 60; // After 24 hours, refresh
                                                      // daily tasks

    public static final String PATTERN_DATE_1 = "yyyyMMdd";
    public static final String PATTERN_DATE_2 = "yyyy-MM-dd";
    public static final String PATTERN_DATE_TIME_1 = "yyyy-MM-dd HH:mm:ss";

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

    public static int getDaysToNow(int previousTime) {
        return (int) ((nowInt() - previousTime) / (24 * 60 * 60));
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
     * 获取开服第N天
     * @param previousTime
     * @return 开服当天为第一天
     */
    public static int getServerOpenDaysToNow(long previousTime) {
        if(previousTime == 0){
            return 0;
        }
        if(isSameDay(previousTime, nowLong())){
            return 1;
        }
        long startOfDay = startOfDay(previousTime);
        return (int) ((nowLong() - startOfDay) / (24 * 60 * 60*1000)) + 1;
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

    public static boolean isSameYear(long time1, long time2) {
        return year(time1) == year(time2);
    }

    public static boolean isSameMonth(long time1, long time2) {
        return isSameYear(time1, time2) && month(time1) == month(time2);
    }

    public static boolean isSameDay(long time1, long time2) {
        return isSameMonth(time1, time2) && dayOfMonth(time1) == dayOfMonth(time2);
    }

    public static boolean isSameHour(long time1, long time2) {
        return isSameDay(time1, time2) && dayOfHour(time1) == dayOfHour(time2);
    }

    public static boolean isSameMinute(long time1, long time2) {
        return isSameHour(time1, time2) && minuteOfHour(time1) == minuteOfHour(time2);
    }

    /**
     * 判断两个日期是不是相邻的两天
     */
    public static boolean isNextDay(long time1, long time2) {
        if (time1 >= time2) {
            Calendar c1 = calendar(time1);
            Calendar c2 = calendar(time2);

            c1.add(Calendar.HOUR, -24);
            return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH) && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
        } else {
            return isNextDay(time2, time1);
        }
    }

    /**
     * 判断两个日期是不是同一周, 星期日为一周开始时间
     */
    public static boolean isSameWeek(long time1, long time2) {
        Calendar earlier = Calendar.getInstance();
        Calendar later = Calendar.getInstance();

        if (time1 < time2) {
            earlier = calendar(time1);
            later = calendar(time2);
        } else {
            earlier = calendar(time2);
            later = calendar(time1);
        }
        if (isSameYear(time1, time2)) {
            int week1 = earlier.get(Calendar.WEEK_OF_YEAR);
            int week2 = later.get(Calendar.WEEK_OF_YEAR);
            if (week1 == week2) {
                return true;
            }
        } else {
            int dayOfWeek = earlier.get(Calendar.DAY_OF_WEEK);
            earlier.add(Calendar.DATE, 7 - dayOfWeek);
            if (isSameYear(earlier.getTimeInMillis(), later.getTimeInMillis())) {
                int week1 = earlier.get(Calendar.WEEK_OF_YEAR);
                int week2 = later.get(Calendar.WEEK_OF_YEAR);
                if (week1 == week2) {
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * 判断两个日期是不是同一周, 星期一为一周开始时间
     */
    public static boolean isSameWeekUsingMonday(long time1, long time2) {
        long weekStart1 = Time.mondayOfCurrentWeek(time1);
        long weekStart2 = Time.mondayOfCurrentWeek(time2);
        return weekStart1 == weekStart2;
    }

    public static int year(long time) {
        return calendar(time).get(Calendar.YEAR);
    }

    /**
     * 调用此方法要特别注意:月份+1
     */
    public static int month(long time) {
        return calendar(time).get(Calendar.MONTH) + 1;
    }
    
    public static int month0(long time) {
        return calendar(time).get(Calendar.MONTH);
    }

    public static int dayOfMonth(long time) {
        return calendar(time).get(Calendar.DAY_OF_MONTH);
    }

    public static int dayOfYear(long time) {
        return calendar(time).get(Calendar.DAY_OF_YEAR);
    }

    public static int dayOfHour(long time) {
        return calendar(time).get(Calendar.HOUR_OF_DAY);
    }
    
    public static int minuteOfHour(long time) {
        return calendar(time).get(Calendar.MINUTE);
    }

    public static Calendar calendar(long time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(time);
        return calendar;
    }

    /**
     * 计算指定当前时间到下一个指定的小时数之间的毫秒数
     */
    public static long millsToSpecificHour(long time, int hour) {
        Calendar calendar = Time.calendar(time);
        if (calendar.get(Calendar.HOUR_OF_DAY) >= hour) {
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.add(Calendar.HOUR, 24);
        } else {
            calendar.set(Calendar.HOUR_OF_DAY, hour);
        }
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis() - time;
    }

    public static long startOfYear(long time) {
        int year = year(time);
        Calendar c = Calendar.getInstance();
        c.set(year, 0, 1, 0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /**
     * 计算指定时间的当天开始时刻
     */
    public static long startOfDay(long time) {
        int year = year(time);
        int month = calendar(time).get(Calendar.MONTH);
        int day = dayOfMonth(time);
        Calendar c2 = Calendar.getInstance();
        c2.set(year, month, day, 0, 0, 0);
        c2.set(Calendar.MILLISECOND, 0);
        return c2.getTimeInMillis();
    }

    public static long startOfHour(long time) {
        int year = year(time);
        int month = calendar(time).get(Calendar.MONTH);
        int day = dayOfMonth(time);
        int hour = dayOfHour(time);
        Calendar c2 = Calendar.getInstance();
        c2.set(year, month, day, hour, 0, 0);
        c2.set(Calendar.MILLISECOND, 0);
        return c2.getTimeInMillis();
    }

    public static long getTimeUTC(int[] dateArr, int[] timeArr) {
        Calendar c2 = Calendar.getInstance();
        c2.set(dateArr[0], dateArr[1] - 1, dateArr[2], timeArr[0], timeArr[1], timeArr[2]);
        c2.set(Calendar.MILLISECOND, 0);
        return c2.getTimeInMillis();
    }

    /**
     * 计算指定时间的本周开始时刻
     */
    public static long startOfWeek(long time) {
        Calendar c = calendar(time);
        int dayOfWeek = c.get(Calendar.DAY_OF_WEEK);
        long start = time - (dayOfWeek - 1) * Time.Day;
        return startOfDay(start) / 1000 * 1000;
    }

    public static long mondayOfWeek(long time) {
        return startOfWeek(time) + Time.Day;
    }

    // 找到大于前时间的最近的周一,如果周1的23:59:59 大于time,那么这个周一也是合法的
    public static long nextMondayRecently(long time) {
        long monday = Time.mondayOfWeek(time);
        monday = monday + Time.Day > time ? monday : monday + Time.Week;
        return monday;
    }
    
    public static void main(String[] args) {
        long time1 = 1477152000000L;
        System.out.println("time1:"+time1);
        System.out.println(nextMondayRecently(time1));
        
        long time2 = time1+ 2*Time.Day;
        System.out.println("time2:"+time2);
        System.out.println(nextMondayRecently(time2));
        
        
        long time3 = time1+ Time.Day +1;
        System.out.println("time3:"+time3);
        System.out.println(nextMondayRecently(time3));

        long now = System.currentTimeMillis();
        for (int hour = 0; hour < 24; ++hour) {
            System.out.println(hour + " " + millsToSpecificHour(now, hour));
        }
    }

    // 本周的周1,如果当前是周日就是6天前
    public static long mondayOfCurrentWeek(long time) {
        long mondayUs = mondayOfWeek(time);
        long retTime = mondayUs;
        if (time < mondayUs) {
            retTime = mondayUs - Time.Week;
        }
        return retTime;
    }

    public static long fridayOfCurrentWeek(long time) {
        long startOfWeek = startOfWeek(time);

        long endOfLoop = startOfWeek + Time.Day * 5;
        long retTime = startOfWeek;
        if (time >= endOfLoop) {
            retTime = endOfLoop;
        } else {
            retTime = endOfLoop - Time.Week;
        }
        return retTime;
    }

    public static long getYYYYMMDDTime(String yyyyMMdd) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(yyyyMMdd).getTime();
        } catch (Exception e) {
            LoggerService.error("{}", e.toString());
            Assertion.isTrue(false, RPCErrorType.ErrorDataError, "parse yyyymmdd time error");
        }
        return 0;
    }

    public static long getDate1(String date) {
        return getTimestamp(date, PATTERN_DATE_1);
    }

    public static long getDate2(String date) {
        return getTimestamp(date, PATTERN_DATE_2);
    }

    /**
     * yyyy-MM-dd HH:mm:ss 转时间戳
     *
     * @param time 格式: yyyy-MM-dd HH:mm:ss
     * @return 毫秒
     */
    public static long getDateTime1(String time) {
        return getTimestamp(time, PATTERN_DATE_TIME_1);
    }

    public static long getTimestamp(String time, String pattern) {
        try {
            return new SimpleDateFormat(pattern).parse(time).getTime();
        } catch (ParseException e) {
            LoggerService.error("time string to timestamp error. time {}", time);
        }
        return 0L;
    }

    // 本周的周1,如果当前是周日就是6天前
    public static int mondayOfCurrentWeekInt(long time) {
        return (int) (mondayOfCurrentWeek(time) / Time.Second);
    }
    
    public static int getDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }

    public static String formatDate2(long time) {
        return new SimpleDateFormat(PATTERN_DATE_2).format(new Date(time));
    }
    
    public static String formatDateTime1(long time) {
        return new SimpleDateFormat(PATTERN_DATE_TIME_1).format(new Date(time));
    }
    
    /**
     * 获取今天到次日0点的剩余秒数
     */
    public static long secondsToNextDay() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return (cal.getTimeInMillis() - nowLong()) / 1000;
    }

    public static String getLocalTimeFormatter(LocalDateTime localDateTime, String formatter){
        DateTimeFormatter df = DateTimeFormatter.ofPattern(formatter);
        return localDateTime.format(df);
    }

    public static LocalDateTime getDateTimeOfTimestamp(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        ZoneId zone = ZoneId.systemDefault();
        return LocalDateTime.ofInstant(instant, zone);
    }
    
    /**
              *  获取本月第一天时间戳
     * @return
     */
    public static long getFirstDayOfMonth() {
    	Calendar c = Calendar.getInstance();
        c.add(Calendar.MONTH, 0); //获取当前月第一天
        c.set(Calendar.DAY_OF_MONTH, 1); //设置为1号,当前日期既为本月第一天
        c.set(Calendar.HOUR_OF_DAY, 0); //将小时至0
        c.set(Calendar.MINUTE, 0); //将分钟至0
        c.set(Calendar.SECOND,0); //将秒至0
        c.set(Calendar.MILLISECOND, 0); //将毫秒至0
        
        return c.getTimeInMillis();
    }
    
    
    /**
                 *    获取本月最后一天时间戳
     * @return
     */
    public static long getLastDayOfMonth() {
    	 Calendar c = Calendar.getInstance();
         c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH)); //获取当前月最后一天
         c.set(Calendar.HOUR_OF_DAY, 23); //将小时至23
         c.set(Calendar.MINUTE, 59); //将分钟至59
         c.set(Calendar.SECOND,59); //将秒至59
         c.set(Calendar.MILLISECOND, 999); //将毫秒至999
         
         return c.getTimeInMillis();
    }
    
    public static long getFirstDayOfYear() {
    	Calendar c = Calendar.getInstance();
    	int year = c.get(Calendar.YEAR);
    	c.clear();
    	c.set(Calendar.YEAR, year);
    	return c.getTimeInMillis();
    }

    public static long addMonth(long time, int num) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(time);
        c.add(Calendar.MONTH, num);
        return c.getTimeInMillis();
    }

    /**
     * 修改时间的年月
     * 
     * @param time 需要修改的时间
     * @param year 指定年份
     * @param month 指定月份(1~12)
     */

    public static long changeDate(long time, int year, int month) {
        return changeDate(time, year, month, 1);
    }
    
    public static long changeDate(long time, int year, int month, int day) {
        Calendar c = calendar(time);
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, month - 1);
        c.set(Calendar.DATE, day);
        return c.getTimeInMillis();
    }

    public static boolean isHour(long time) {
        Calendar cal = calendar(time);
        return cal.get(Calendar.MINUTE) == 0 && cal.get(Calendar.SECOND) == 0 && cal.get(Calendar.MILLISECOND) == 0;
    }

    // 两个时间差距不超过一天
    public static boolean close(long fromTime, long toTime) {
        return toTime > fromTime && (toTime - fromTime) < Day;
    }

    public static int getDate(long time) {
        try {
            String s = new SimpleDateFormat(PATTERN_DATE_1).format(time);
            return Integer.parseInt(s);
        } catch (Exception e) {
            LoggerService.error("time stamp to data error. time {}", time);
        }
        return 0;
    }

    public static long changeHour(long time, int hour) {
        return changeTime(time, hour, -1, -1);
    }

    public static long changeTime(long time, int hour, int minute, int second) {
        Calendar calendar = calendar(time);
        if (hour > 0) {
            calendar.set(Calendar.HOUR_OF_DAY, hour);
        }
        if (minute > 0) {
            calendar.set(Calendar.MINUTE, minute);
        }
        if (second > 0) {
            calendar.set(Calendar.SECOND, second);
        }
        return calendar.getTimeInMillis();
    }
}
