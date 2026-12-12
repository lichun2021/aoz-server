package com.camelgames.doomsdayserver.supercarnival.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "super_carnival_match_")
public class SuperCarnivalMatch extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_carnival_match";

    private long id;
    private long weekStartTime;
    private int serverId;
    private String groupId = "";
    private long topUserPowerSum;
    private int lastFightServer;
    private long warCreateTime = 0; //相关的跨服激战战斗创建的时间
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.weekStartTime = rs.getLong("week_start_time");
        this.serverId = rs.getInt("server_id");
        this.groupId = rs.getString("group_id");
        this.topUserPowerSum = rs.getLong("top_user_power_sum");
        this.lastFightServer = rs.getInt("last_fight_server");
        this.warCreateTime = rs.getLong("war_create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "week_start_time", "server_id", "group_id", "top_user_power_sum", "last_fight_server", "war_create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.weekStartTime, this.serverId, this.groupId, this.topUserPowerSum, this.lastFightServer, this.warCreateTime };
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
        return new String[] { "week_start_time" };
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
        return new long[] { this.weekStartTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getWeekStartTime() {
        return weekStartTime;
    }

    public int getServerId() {
        return serverId;
    }

    public String getGroupId() {
        return groupId;
    }

    public long getTopUserPowerSum() {
        return topUserPowerSum;
    }

    public void setTopUserPowerSum(long topUserPowerSum) {
        this.topUserPowerSum = topUserPowerSum;
    }

    public int getLastFightServer() {
        return lastFightServer;
    }

    public void setLastFightServer(int lastFightServer) {
        this.lastFightServer = lastFightServer;
    }

    public void setWeekStartTime(long weekStartTime) {
        this.weekStartTime = weekStartTime;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public long getWarCreateTime() {
        return warCreateTime;
    }

    public void setWarCreateTime(long warCreateTime) {
        this.warCreateTime = warCreateTime;
    }

}
