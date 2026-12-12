package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "user_anni_act")
public class UserAnniversaryActivity extends UserActivityBasic {
    private static final long serialVersionUID = 6321705644673539713L;
    public static final String EntryTableName = "user_anniversary_act";
    
    private int enterCityLevel;
    private long lastPopTime;
    private int popCount;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        enterCityLevel = rs.getInt("enter_city_level");
        lastPopTime=  rs.getLong("last_pop_time");
        popCount = rs.getInt("pop_count");
    }
    
    @Override
    protected String[] getExtraColumns() {
        return new String[] { "enter_city_level", "last_pop_time", "pop_count" };
    }
    
    @Override
    protected Object[] getExtraValues() {
        return new Object[] { enterCityLevel, lastPopTime, popCount };
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public int getEnterCityLevel() {
        return enterCityLevel;
    }
    public void setEnterCityLevel(int level) {
        enterCityLevel = level;
    }
    
    public long getLastPopTime() {
        return lastPopTime;
    }
    public void setLastPopTime(long t) {
        lastPopTime = t;
    }

    public int getPopCount() {
        return popCount;
    }

    public void setPopCount(int popCount) {
        this.popCount = popCount;
    }
}
