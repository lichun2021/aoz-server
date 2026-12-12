package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "operate_valley_item_log")
public class OperateValleyItemLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_valley_item_log";
    private String name;
    private int gid;
    private int level;
    private int count;
    private double currentPay;
    

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.name = rs.getString("name");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.currentPay = rs.getDouble("current_pay");

    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "name", "gid", "level", "count", "current_pay" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, name, gid, level, count, currentPay };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getGid() {
        return gid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public double getCurrentPay() {
        return currentPay;
    }

    public void setCurrentPay(double currentPay) {
        this.currentPay = currentPay;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

}