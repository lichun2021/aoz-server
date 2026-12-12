package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "anpc_i")
public class ActivityNpcNodeInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 7296295084705805108L;

    public static final transient String EntryTableName = "activity_npc_node";

    private long id;
    private int gid;
    private int level;
    private int fightCount;
    private double hp;
    private long nodeId;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.fightCount = rs.getInt("fight_count");
        this.hp = rs.getDouble("hp");
        this.nodeId = rs.getLong("node_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "gid", "level", "fight_count", "hp","node_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, gid, level, fightCount, hp ,nodeId};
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
        return new long[] { id };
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

    public void setBossLeftHp(double hp) {
        this.hp = hp;

    }

    public double getLeftHp() {
        return hp;
    }

    public long getId() {
        return id;
    }


    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public void setLeftHp(double hp2) {
        this.hp = hp2;
    }

    public void setNodeId(long nodeId2) {
        this.nodeId = nodeId2;
    }

    public long getNodeId() {
        return nodeId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
