package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "summonni")
public class SummonMonsterNodeInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 7296295084705805108L;

    public static final transient String EntryTableName = "summon_monster_node";

    private long id;
    private long allianceId;
    private int gid;
    private int level;
    private double hp;
    private long nodeId;
    private long summonUser;
    private int summonTime = Time.nowInt();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.hp = rs.getDouble("hp");
        this.nodeId = rs.getLong("node_id");
        this.summonUser = rs.getLong("summon_user");
        this.summonTime = rs.getInt("summon_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "gid", "level", "hp", "node_id", "summon_user", "summon_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.gid, this.level, this.hp, this.nodeId, this.summonUser, this.summonTime };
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
        return new String[] { "alliance_id" };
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
        return new long[] { this.allianceId };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public double getHp() {
        return hp;
    }

    public long getNodeId() {
        return nodeId;
    }

    public long getSummonUser() {
        return summonUser;
    }

    public int getSummonTime() {
        return summonTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setHp(double hp) {
        this.hp = hp;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public void setSummonUser(long summonUser) {
        this.summonUser = summonUser;
    }

    public void setSummonTime(int summonTime) {
        this.summonTime = summonTime;
    }

}
