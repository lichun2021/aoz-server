package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.service.PopularityManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Calendar;

@CacheAnnotation(prefix = "user_popularity_n")
public class UserPopularityNew extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 6064111805999012846L;
    public static final String EntryTableName = "user_popularity_new";

    private long id;
    long userId;
    private int yearId;
    // 加入联盟后n天内不算声望, 可以参与排行以及发奖
    private long cd;
    private int mth1;
    private int mth2;
    private int mth3;
    private int mth4;
    private int mth5;
    private int mth6;
    private int mth7;
    private int mth8;
    private int mth9;
    private int mth10;
    private int mth11;
    private int mth12;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.yearId = rs.getInt("year_id");
        this.cd = rs.getLong("cd");
        this.mth1 = rs.getInt("mth1");
        this.mth2 = rs.getInt("mth2");
        this.mth3 = rs.getInt("mth3");
        this.mth4 = rs.getInt("mth4");
        this.mth5 = rs.getInt("mth5");
        this.mth6 = rs.getInt("mth6");
        this.mth7 = rs.getInt("mth7");
        this.mth8 = rs.getInt("mth8");
        this.mth9 = rs.getInt("mth9");
        this.mth10 = rs.getInt("mth10");
        this.mth11 = rs.getInt("mth11");
        this.mth12 = rs.getInt("mth12");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{
                "id", "user_id", "year_id", "cd",
                "mth1", "mth2", "mth3", "mth4",
                "mth5", "mth6", "mth7", "mth8",
                "mth9", "mth10", "mth11", "mth12"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{
                this.id, this.userId, this.yearId, this.cd,
                this.mth1, this.mth2, this.mth3, this.mth4,
                this.mth5, this.mth6, this.mth7, this.mth8,
                this.mth9, this.mth10, this.mth11, this.mth12
        };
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
        return new String[]{"user_id"};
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
        return new long[]{userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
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

    public int getYearId() {
        return yearId;
    }

    public void setYearId(int yearId) {
        this.yearId = yearId;
    }

    public long getCd() {
        return cd;
    }

    public void setCd(long cd) {
        this.cd = cd;
    }

    public int getMth1() {
        return mth1;
    }

    public void setMth1(int mth1) {
        this.mth1 = mth1;
    }

    public int getMth2() {
        return mth2;
    }

    public void setMth2(int mth2) {
        this.mth2 = mth2;
    }

    public int getMth3() {
        return mth3;
    }

    public void setMth3(int mth3) {
        this.mth3 = mth3;
    }

    public int getMth4() {
        return mth4;
    }

    public void setMth4(int mth4) {
        this.mth4 = mth4;
    }

    public int getMth5() {
        return mth5;
    }

    public void setMth5(int mth5) {
        this.mth5 = mth5;
    }

    public int getMth6() {
        return mth6;
    }

    public void setMth6(int mth6) {
        this.mth6 = mth6;
    }

    public int getMth7() {
        return mth7;
    }

    public void setMth7(int mth7) {
        this.mth7 = mth7;
    }

    public int getMth8() {
        return mth8;
    }

    public void setMth8(int mth8) {
        this.mth8 = mth8;
    }

    public int getMth9() {
        return mth9;
    }

    public void setMth9(int mth9) {
        this.mth9 = mth9;
    }

    public int getMth10() {
        return mth10;
    }

    public void setMth10(int mth10) {
        this.mth10 = mth10;
    }

    public int getMth11() {
        return mth11;
    }

    public void setMth11(int mth11) {
        this.mth11 = mth11;
    }

    public int getMth12() {
        return mth12;
    }

    public void setMth12(int mth12) {
        this.mth12 = mth12;
    }

    /**
     * 把声望值记录到对应的月份中
     *
     * @param count 增加的声望值
     */
    public void addPopularity(int count) {
        if (PopularityManager.instance.isTest()) {
            addPopularity(count, PopularityManager.instance.getTestMonth0());
            return;
        }
        addPopularity(count, Time.month0(Time.nowLong()));
    }

    /**
     * 增加声望值
     *
     * @param count 增加的声望值
     * @param month 月份[0,11]
     */
    public void addPopularity(int count, int month) {
        if (month == Calendar.JANUARY) {
            this.mth1 += count;
        } else if (month == Calendar.FEBRUARY) {
            this.mth2 += count;
        } else if (month == Calendar.MARCH) {
            this.mth3 += count;
        } else if (month == Calendar.APRIL) {
            this.mth4 += count;
        } else if (month == Calendar.MAY) {
            this.mth5 += count;
        } else if (month == Calendar.JUNE) {
            this.mth6 += count;
        } else if (month == Calendar.JULY) {
            this.mth7 += count;
        } else if (month == Calendar.AUGUST) {
            this.mth8 += count;
        } else if (month == Calendar.SEPTEMBER) {
            this.mth9 += count;
        } else if (month == Calendar.OCTOBER) {
            this.mth10 += count;
        } else if (month == Calendar.NOVEMBER) {
            this.mth11 += count;
        } else if (month == Calendar.DECEMBER) {
            this.mth12 += count;
        }
    }

    /**
     * 获取对应月份的联盟专属声望值
     *
     * @param month 月份:[0, 11]
     * @return
     */
    public int getPopularity(int month) {
        if (month == Calendar.JANUARY) {
            return this.mth1;
        } else if (month == Calendar.FEBRUARY) {
            return this.mth2;
        } else if (month == Calendar.MARCH) {
            return this.mth3;
        } else if (month == Calendar.APRIL) {
            return this.mth4;
        } else if (month == Calendar.MAY) {
            return this.mth5;
        } else if (month == Calendar.JUNE) {
            return this.mth6;
        } else if (month == Calendar.JULY) {
            return this.mth7;
        } else if (month == Calendar.AUGUST) {
            return this.mth8;
        } else if (month == Calendar.SEPTEMBER) {
            return this.mth9;
        } else if (month == Calendar.OCTOBER) {
            return this.mth10;
        } else if (month == Calendar.NOVEMBER) {
            return this.mth11;
        } else if (month == Calendar.DECEMBER) {
            return this.mth12;
        } else {
            return 0;
        }
    }

    // 获取年度声望
    public int getAnnualPopularity() {
        return mth1 + mth2 + mth3 + mth4 + mth5 + mth6 + mth7 + mth8 + mth9 + mth10 + mth11 + mth12;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}