package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Calendar;

@CacheAnnotation(prefix = "uranium_card_")
public class UraniumCardInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "uranium_card";

    long userId;
    long startTime;
    long endTime;
    long lastRewardTime;
    transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        startTime = rs.getLong("start_time");
        endTime = rs.getLong("end_time");
        lastRewardTime = rs.getLong("last_reward_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "start_time", "last_reward_time", "end_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, startTime, lastRewardTime, endTime };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;

    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        Calendar startCal = Calendar.getInstance();
        startCal.setTimeInMillis(startTime);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        this.startTime = startCal.getTimeInMillis();
    }

    public long getLastRewardTime() {
        return lastRewardTime;
    }

    public void setLastRewardTime(long lastRewardTime) {
        this.lastRewardTime = lastRewardTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        Calendar startCal = Calendar.getInstance();
        startCal.setTimeInMillis(endTime);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        this.endTime = startCal.getTimeInMillis();
    }

    public int getLeftDays() {
        int count = GameUtility.getDateDiff(Time.nowLong(), getEndTime());
        if (hasGiveRewardToday()) {
            count--;
        }
        count = Math.max(0, count);
        return count;
    }

    public boolean hasGiveRewardToday() {
        return GameUtility.isSameDate(Time.nowLong(), lastRewardTime);
    }

    public int getExpireTimeInt() {
        return (int) (this.endTime / Time.Second);
    }

    public boolean isTakeEffect() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }
    
    public void doRefund() {
        this.startTime = 0;
        this.endTime = 0;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
