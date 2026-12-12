package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "udt_")
public class UserDailyTask extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "user_daily_task";

    private long userId;
    private long refreshTime = Time.nowLong();
    private List<Integer> indexList = Lists.newArrayList();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.refreshTime = rs.getLong("refresh_time");
        this.indexList = GameUtility.convertStringToList(rs.getString("index_list"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "refresh_time", "index_list" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.refreshTime, GameUtility.convertListToString(this.indexList) };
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

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public List<Integer> getIndexList() {
        return indexList;
    }

    public void setIndexList(List<Integer> indexList) {
        this.indexList = indexList;
    }

    public boolean needClear() {
        return !Time.isSameDay(this.refreshTime, Time.nowLong());
    }

    public void clear() {
        this.refreshTime = Time.nowLong();
        this.indexList = Lists.newArrayList();
    }

    public void addFinishIndex(int index) {
        if (!this.indexList.contains(index))
            this.indexList.add(index);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
