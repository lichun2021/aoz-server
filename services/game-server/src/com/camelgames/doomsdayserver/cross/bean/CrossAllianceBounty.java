package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_alli_bounty")
public class CrossAllianceBounty extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 324155739253103588L;
    public transient final static String EntryTableName = "cross_alli_bounty";
    private transient Object[] oldColumnValue;

    private long id;
    private long activityId;
    private int serverId;
    private long serverGroupId;
    private long matchGroupId;
    private long allianceId;
    private long power;
    private long bounty;
    private long lastUpdateTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.serverId = rs.getInt("server_id");
        this.serverGroupId = rs.getInt("server_group_id");
        this.matchGroupId = rs.getInt("match_group_id");
        this.allianceId = rs.getLong("alliance_id");
        this.power = rs.getLong("power");
        this.bounty = rs.getLong("bounty");
        this.lastUpdateTime = rs.getLong("last_update_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "server_id", "server_group_id", "match_group_id", "alliance_id", "power", "bounty", "last_update_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, activityId, serverId, serverGroupId, matchGroupId, allianceId, power, bounty, lastUpdateTime };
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long id) {
        this.activityId = id;
    }
    
    public int getServerId() {
        return serverId;
    }
    
    public void setServerId(int id) {
        this.serverId = id;
    }
    
    public long getServerGroupId() {
        return serverGroupId;
    }
    
    public void setServerGroupId(long id) {
        this.serverGroupId = id;
    }
    
    public long getMatchGroupId() {
        return matchGroupId;
    }
    
    public void setMatchGroupId(long id) {
        this.matchGroupId = id;
    }
    
    public long getAllianceId() {
        return allianceId;
    }
    
    public void setAllianceId(long id) {
        this.allianceId = id;
    }
    
    public long getPower() {
        return power;
    }
    
    public void setPower(long p) {
        this.power = p;
    }
    
    public long getBounty() {
        return bounty;
    }
    
    public void setBounty(long b) {
        this.bounty = b;
    }
    
    public void addBounty(long b) {
        this.bounty += b;
    }
    
    public long getLastUpdateTime() {
        return lastUpdateTime;
    }
    
    public void setLastUpdateTime(long t) {
        this.lastUpdateTime = t;
    }
}
