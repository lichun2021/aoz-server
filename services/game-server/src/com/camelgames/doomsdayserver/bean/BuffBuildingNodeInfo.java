package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * buff建筑
 * 
 */
@CacheAnnotation(prefix = "buffBuilding_i")
public class BuffBuildingNodeInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 3971288553859601081L;
    long id;
    long nodeId;
    int gid;
    int level;
    long createTime;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        nodeId = rs.getLong("node_id");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
        createTime = rs.getLong("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "gid", "node_id", "create_time", "level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, gid, nodeId, createTime, level };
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
        return "buff_building_node";
    }

    @Override
    public boolean isArrayElement() {
        return false;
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

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}