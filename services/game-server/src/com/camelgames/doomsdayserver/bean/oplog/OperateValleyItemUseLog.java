package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "operate_valley_item_use_log")
public class OperateValleyItemUseLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_valley_item_use_log";
    private String name;
    private int gid;
    private int level;
    private int count;
    private double currentPay;
    private String ftype;
    private long warId;
    private int nodeId;
    private long targetUserId;
    private String targetUserName;
    private int targetUserCityLv;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.name = rs.getString("name");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.currentPay = rs.getDouble("current_pay");
        this.ftype = rs.getString("ftype");
        this.warId = rs.getLong("war_id");
        this.nodeId = rs.getInt("node_id");
        this.targetUserId = rs.getLong("target_user_id");
        this.targetUserName = rs.getString("target_user_name");
        this.targetUserCityLv = rs.getInt("target_user_city_lv");

    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "name", "gid", "level", "count", "current_pay", "ftype", "war_id", "node_id", "target_user_id",
                "target_user_name", "target_user_city_lv" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, name, gid, level, count, currentPay, ftype, warId, nodeId, targetUserId, targetUserName, targetUserCityLv };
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

    public String getFtype() {
        return ftype;
    }

    public void setFtype(String ftype) {
        this.ftype = ftype;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getTargetUserName() {
        return targetUserName;
    }

    public void setTargetUserName(String targetUserName) {
        this.targetUserName = targetUserName;
    }

    public int getTargetUserCityLv() {
        return targetUserCityLv;
    }

    public void setTargetUserCityLv(int targetUserCityLv) {
        this.targetUserCityLv = targetUserCityLv;
    }

}