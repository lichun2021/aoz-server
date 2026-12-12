package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "wmni")
public class WaterMonsterNodeInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 7296295084705805108L;

    public static final transient String EntryTableName = "water_monster_node";

    private long id;
    private int gid;
    private int level;
    private double hp;
    private long nodeId;
    private long activityId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.hp = rs.getDouble("hp");
        this.nodeId = rs.getLong("node_id");
        this.activityId = rs.getLong("activity_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "gid", "level", "hp", "node_id", "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.gid, this.level, this.hp, this.nodeId, this.activityId };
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
        return new String[] { "id" };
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
        return new long[] { this.id };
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

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public long getNodeId() {
        return nodeId;
    }

    public double getHp() {
        return hp;
    }

    public WaterMonsterNodeInfo setId(long id) {
        this.id = id;
        return this;
    }

    public WaterMonsterNodeInfo setGid(int gid) {
        this.gid = gid;
        return this;
    }

    public WaterMonsterNodeInfo setLevel(int level) {
        this.level = level;
        return this;
    }

    public WaterMonsterNodeInfo setNodeId(long nodeId) {
        this.nodeId = nodeId;
        return this;
    }

    public WaterMonsterNodeInfo setHp(double hp) {
        this.hp = hp;
        return this;
    }

    public long getActivityId() {
        return activityId;
    }

    public WaterMonsterNodeInfo setActivityId(long activityId) {
        this.activityId = activityId;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
