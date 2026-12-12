package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.ServerEnums.ReviewPopType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "user_pop_")
public class UserReviewPop extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_review_pop";

    private long id;
    private long userId;
    private int gid;
    private int totalCount;
    private int dailyCount;
    private long reviewPopTime;
    private String value1 = "";
    private String value2 = "";
    private String value3 = "";
    private ReviewPopType reviewPopType = ReviewPopType.None;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.totalCount = rs.getInt("total_count");
        this.dailyCount = rs.getInt("daily_count");
        this.reviewPopTime = rs.getLong("review_pop_time");
        this.reviewPopType = IdEnum.get(ReviewPopType.class, rs.getInt("review_pop_type"));
        this.value1 = rs.getString("value1");
        this.value2 = rs.getString("value2");
        this.value3 = rs.getString("value3");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "total_count", "daily_count", "review_pop_time", "review_pop_type", "value1", "value2", "value3" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid, this.totalCount, this.dailyCount, this.reviewPopTime, this.reviewPopType.id(), this.value1, this.value2, this.value3 };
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

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getDailyCount() {
        return dailyCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public void setDailyCount(int dailyCount) {
        this.dailyCount = dailyCount;
    }

    public long getReviewPopTime() {
        return reviewPopTime;
    }

    public void setReviewPopTime(long reviewPopTime) {
        this.reviewPopTime = reviewPopTime;
    }

    public ReviewPopType getReviewPopType() {
        return reviewPopType;
    }

    public void setReviewPopType(ReviewPopType reviewPopType) {
        this.reviewPopType = reviewPopType;
    }

    public String getValue1() {
        return value1;
    }

    public String getValue2() {
        return value2;
    }

    public String getValue3() {
        return value3;
    }

    public void setValue1(String value1) {
        this.value1 = value1;
    }

    public void setValue2(String value2) {
        this.value2 = value2;
    }

    public void setValue3(String value3) {
        this.value3 = value3;
    }

    public boolean isValid() {
        return !this.value1.isEmpty() && this.reviewPopType == ReviewPopType.None && Time.isSameDay(reviewPopTime, Time.nowLong());
    }

    public boolean needClear() {
        if (this.reviewPopType == ReviewPopType.None)
            return this.reviewPopTime == 0;

        if (this.reviewPopType == ReviewPopType.Reject)
            return true;

        if (this.reviewPopType == ReviewPopType.RejectTemp)
            return !Time.isSameDay(this.reviewPopTime, Time.nowLong());
        return true;
    }

    public void clear() {
        this.reviewPopTime = 0;
        this.dailyCount = 0;
        this.value1 = "";
        this.value2 = "";
        this.value3 = "";
        this.reviewPopType = ReviewPopType.None;
    }

    public void addReviewPopCount() {
        this.reviewPopTime = Time.nowLong();
        this.dailyCount++;
        this.totalCount++;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}