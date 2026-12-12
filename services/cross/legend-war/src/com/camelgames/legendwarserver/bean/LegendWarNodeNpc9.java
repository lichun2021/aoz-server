package com.camelgames.legendwarserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "legend_war_node_npc9")
public class LegendWarNodeNpc9 extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3971288553859601087L;

    public static final String EntryTableName = "legend_war_node_npc9";

    private long id;
    private long nodeId;
    private long warId;
    private int gid;
    private int level;
    private int createTime;
    private long shield;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.nodeId = rs.getLong("node_id");
        this.warId = rs.getLong("war_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.createTime = rs.getInt("create_time");
        this.shield = rs.getLong("shield");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "node_id", "war_id", "gid", "level", "create_time", "shield" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.nodeId, this.warId, this.gid, this.level, this.createTime, this.shield };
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
        return new String[] { "node_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { nodeId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public boolean needClear() {
        return Time.nowInt() - createTime / 1000 > GlobalConf.instance.getResourceNodeLifeTime();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getShield() {
        return shield;
    }

    public void setShield(long shield) {
        this.shield = shield;
    }

}