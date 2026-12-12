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

@CacheAnnotation(prefix = "week_card_info_")
public class WeekCardInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "week_card_info";

    private long id;
    private long userId;
    private int gid;
    private long startTime;
    private long endTime;
    private long lastRewardTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.lastRewardTime = rs.getLong("last_reward_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "start_time", "last_reward_time", "end_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, startTime, lastRewardTime, endTime };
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public long getEntryObjectId() {
        return id;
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

    public void setEndTimeSpecial(long endTime) {
        this.endTime = endTime;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public int getGid() {
        return gid;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }
    
    public void doRefund() {
        this.startTime = 0;
        this.endTime = 0;
    }

    public int getExpireTimeInt() {
        return (int) (this.endTime / Time.Second);
    }

}