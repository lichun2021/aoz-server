package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "ui_markdata")
public class UserMarketData extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4501685096342415379L;

    long userId;
    int createTime;
    int cityLevel;
    boolean moveCity;
    boolean tutorial10;
    boolean changeName;
    boolean joinAlliance;

    transient Object[] oldValues;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        createTime = rs.getInt("create_time");
        cityLevel = rs.getInt("city_level");
        moveCity = rs.getBoolean("move_city");
        tutorial10 = rs.getBoolean("tutorial10");
        changeName = rs.getBoolean("nickname");
        joinAlliance = rs.getBoolean("alliance");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "create_time", "city_level", "move_city", "tutorial10", "nickname", "alliance" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, createTime, cityLevel, moveCity, tutorial10, changeName, joinAlliance };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        oldValues = oldColumnValue;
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
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return "user_market_data";
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public boolean isMoveCity() {
        return moveCity;
    }

    public void setMoveCity(boolean moveCity) {
        this.moveCity = moveCity;
    }

    public boolean isTutorial10() {
        return tutorial10;
    }

    public void setTutorial10(boolean tutorial10) {
        this.tutorial10 = tutorial10;
    }

    public boolean isChangeName() {
        return changeName;
    }

    public void setChangeName(boolean changeName) {
        this.changeName = changeName;
    }

    public boolean isJoinAlliance() {
        return joinAlliance;
    }

    public void setJoinAlliance(boolean joinAlliance) {
        this.joinAlliance = joinAlliance;
    }

    public Object[] getOldValues() {
        return oldValues;
    }

    public void setOldValues(Object[] oldValues) {
        this.oldValues = oldValues;
    }

}
