package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "pve_c_n_info")
public class PveChapterNodeInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 2721289478605371034L;

    public static final String EntryTableName = "pve_chapter_node_info";

    private long id;
    private int gid;
    private int level;
    private long nodeId;
    private long userId;
    private int createTime = Time.nowInt();
    private int lastAttackTime = Time.nowInt();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.nodeId = rs.getLong("node_id");
        this.userId = rs.getLong("user_id");
        this.createTime = rs.getInt("create_time");
        this.lastAttackTime = rs.getInt("last_attack_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "gid", "level", "node_id", "user_id", "create_time", "last_attack_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.gid, this.level, this.nodeId, this.userId, this.createTime, this.lastAttackTime };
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public long getUserId() {
        return userId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public int getLastAttackTime() {
        return lastAttackTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public void setLastAttackTime(int lastAttackTime) {
        this.lastAttackTime = lastAttackTime;
    }

}
