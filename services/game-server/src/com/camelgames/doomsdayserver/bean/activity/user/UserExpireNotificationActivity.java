package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "UserExpireNotificationActivity_")
public class UserExpireNotificationActivity extends UserActivityBasic {

    private Map<Integer, Integer> achieveInfo = Maps.newHashMap();
    private Map<Long, Long> timesInfo = Maps.newHashMap(); // key:date+subId value:date
    private Map<Integer, Integer> countInfo = Maps.newHashMap();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.achieveInfo = GameUtility.convertListStringToMap(rs.getString("achieve_info"));
        this.timesInfo = GameUtility.convertListStringToLongMap(rs.getString("times_info"));
        this.countInfo = GameUtility.convertListStringToMap(rs.getString("count_info"));
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "achieve_info", "times_info", "count_info" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { GameUtility.convertIntMapToStr(this.achieveInfo), GameUtility.convertLongMapToStr(this.timesInfo), GameUtility.convertIntMapToStr(this.countInfo) } ;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return "user_expire_notification_activity";
    }

    public void recordAchieve(int subActivityId) {
        achieveInfo.put(subActivityId, 1);
    }

    public void recordCount(int subActivityId, int count) {
        if (countInfo.containsKey(subActivityId)) {
            int result = countInfo.get(subActivityId) + count;
            countInfo.put(subActivityId, result > 0 ? result : 0);
        } else {
            countInfo.put(subActivityId, count > 0 ? count : 0);
        }
    }

    public boolean reachDailyLimit(int date) {
        int count = 0;
        for (long recordDate : timesInfo.values()) {
            if (recordDate == date) {
                count += 1;
            }
        }
        return count >= 3;
    }

    public void recordNotificationTimes(int date, int subTaskId ) {
        long timeKey = ((long)date << 32) + subTaskId;
        timesInfo.put(timeKey, (long)date);
    }

    public boolean needNotification(int date, int subTaskId) {
        long timeKey = ((long)date << 32) + subTaskId;
        return achieveInfo.getOrDefault(subTaskId, 0) == 0 && timesInfo.getOrDefault(timeKey, 0L) == 0;
    }

    public boolean needItemNotification(int date, int subTaskId) {
        long timeKey = ((long)date << 32) + subTaskId;
        return countInfo.getOrDefault(subTaskId, 0) > 0 && timesInfo.getOrDefault(timeKey, 0L) == 0;
    }

    public void setAchieveInfo(Map<Integer, Integer> achieveInfo) {
        this.achieveInfo = achieveInfo;
    }

    public void setTimesInfo(Map<Long, Long> timesInfo) {
        this.timesInfo = timesInfo;
    }

    public void setCountInfo(Map<Integer, Integer> countInfo) {
        this.countInfo = countInfo;
    }
}
