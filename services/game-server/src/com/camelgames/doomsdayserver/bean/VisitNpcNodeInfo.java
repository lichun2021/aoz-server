package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "visit_n_n_i")
public class VisitNpcNodeInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "visit_npc_node";

    private long id;
    private int gid;
    private int level;
    private long nodeId;
    private long createTime = Time.nowLong();
    private long activityId;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.nodeId = rs.getLong("node_id");
        this.createTime = rs.getLong("create_time");
        this.activityId = rs.getLong("activity_id");
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.nodeId };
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
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "gid", "level", "node_id", "create_time", "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.gid, this.level, this.nodeId, this.createTime, this.activityId };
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
        return new String[] { "node_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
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

    public VisitNpcNodeInfo setId(long id) {
        this.id = id;
        return this;
    }

    public VisitNpcNodeInfo setGid(int gid) {
        this.gid = gid;
        return this;
    }

    public VisitNpcNodeInfo setLevel(int level) {
        this.level = level;
        return this;
    }

    public VisitNpcNodeInfo setNodeId(long nodeId) {
        this.nodeId = nodeId;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public VisitNpcNodeInfo setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public long getActivityId() {
        return activityId;
    }

    public VisitNpcNodeInfo setActivityId(long activityId) {
        this.activityId = activityId;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
