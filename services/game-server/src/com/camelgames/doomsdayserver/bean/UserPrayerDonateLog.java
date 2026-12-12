package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "u_prayer_donate_l")
public class UserPrayerDonateLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -3618553449609543197L;

    public static final String EntryTableName = "user_prayer_donate_log";

    private long userId;
    private long allianceId;
    private int prayer;
    private int score;
    private int lastTime;
    private int dayCount;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.score = rs.getInt("score");
        this.prayer = rs.getInt("prayer_card");
        this.lastTime = rs.getInt("last_time");
        this.dayCount = rs.getInt("day_count");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "alliance_id", "score", "prayer_card", "last_time", "day_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.allianceId, this.score, this.prayer, this.lastTime, this.dayCount };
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
        return new String[] { "alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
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

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getPrayer() {
        return prayer;
    }

    public void setPrayer(int prayer) {
        this.prayer = prayer;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void clear(long newAllianceId) {
        this.allianceId = newAllianceId;
        this.score = 0;
        this.prayer = 0;
    }

    public void donate(int prayer, int score) {
        this.score = this.score + score;
        this.prayer = this.prayer + prayer;
        if (GameUtility.isIntTimeSameDate(this.lastTime, Time.nowInt())) {
            this.lastTime = Time.nowInt();
            this.dayCount = this.dayCount + prayer;

        } else {
            this.lastTime = Time.nowInt();
            this.dayCount = prayer;
        }
    }

    public int getLastTime() {
        return lastTime;
    }

    public void setLastTime(int lastTime) {
        this.lastTime = lastTime;
    }

    public int getDayCount() {
        return dayCount;
    }

    public void setDayCount(int dayCount) {
        this.dayCount = dayCount;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public boolean resetBySameDay() {
        if (!GameUtility.isIntTimeSameDate(this.lastTime, Time.nowInt())) {
            this.lastTime = Time.nowInt();
            this.dayCount = 0;
            return true;
        }
        return false;
    }
}
