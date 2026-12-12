package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "u_donate_l")
public class UserDonateLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4505904720404938343L;

    public static final String EntryTableName = "user_donate_log";

    private long userId;
    private long allianceId;
    private int historyDonate;
    private int weekDonate;
    private long weekDonateTime;
    private int dailyDonate;
    private long dailyDonateTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.historyDonate = rs.getInt("history_donate");
        this.weekDonate = rs.getInt("week_donate");
        this.weekDonateTime = rs.getLong("week_donate_time");
        this.dailyDonate = rs.getInt("daily_donate");
        this.dailyDonateTime = rs.getLong("daily_donate_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "alliance_id", "history_donate", "week_donate", "week_donate_time", "daily_donate", "daily_donate_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.allianceId, this.historyDonate, this.weekDonate, this.weekDonateTime, this.dailyDonate, this.dailyDonateTime };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getHistoryDonate() {
        return historyDonate;
    }

    public int getWeekDonate() {
        return weekDonate;
    }

    public long getWeekDonateTime() {
        return weekDonateTime;
    }

    public int getDailyDonate() {
        return dailyDonate;
    }

    public long getDailyDonateTime() {
        return dailyDonateTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setHistoryDonate(int historyDonate) {
        this.historyDonate = historyDonate;
    }

    public void setWeekDonate(int weekDonate) {
        this.weekDonate = weekDonate;
    }

    public void setWeekDonateTime(long weekDonateTime) {
        this.weekDonateTime = weekDonateTime;
    }

    public void setDailyDonate(int dailyDonate) {
        this.dailyDonate = dailyDonate;
    }

    public void setDailyDonateTime(long dailyDonateTime) {
        this.dailyDonateTime = dailyDonateTime;
    }

    public int getDonate(RankInfoType rankInfoType) {
        int donate = 0;
        long now = Time.nowLong();

        if (rankInfoType == RankInfoType.AllianceDonateDaily) {
            if (Time.isSameDay(this.dailyDonateTime, now))
                donate = this.dailyDonate;
        } else if (rankInfoType == RankInfoType.AllianceDonateWeek) {
            if (Time.isSameWeek(this.weekDonateTime, now))
                donate = this.weekDonate;
        } else if (rankInfoType == RankInfoType.AllianceDonateHistory) {
            donate = this.historyDonate;
        }

        return donate;
    }

    public void clear(long newAllianceId) {
        this.allianceId = newAllianceId;
        this.historyDonate = this.weekDonate = this.dailyDonate = 0;
        this.weekDonateTime = this.dailyDonateTime = 0;
    }

    public void donate(int score) {
        long now = Time.nowLong();
        if (Time.isSameDay(now, this.dailyDonateTime)) {
            this.dailyDonate += score;
        } else {
            this.dailyDonate = score;
        }
        this.dailyDonateTime = now;

        if (Time.isSameWeek(now, this.weekDonateTime)) {
            this.weekDonate += score;
        } else {
            this.weekDonate = score;
        }
        this.weekDonateTime = now;

        this.historyDonate += score;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
