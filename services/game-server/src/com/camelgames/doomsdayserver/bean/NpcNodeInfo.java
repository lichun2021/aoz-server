package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

/**
 * 目前只包括npc1(监牢),npc2(营寨),npc3(传说之地)， 龙穴不入库
 * 
 */
@CacheAnnotation(prefix = "npc_i")
public class NpcNodeInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 3971288553859601087L;
    long id;
    long nodeId;
    int gid;
    int level;
    long createTime;
    int leftCount;
    List<Long> visitors = new ArrayList<Long>();
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        nodeId = rs.getLong("node_id");
        gid = rs.getInt("gid");
        leftCount = rs.getInt("left_count");
        level = rs.getInt("level");
        createTime = rs.getLong("create_time");
        visitors = GameUtility.splitAsLongList(rs.getString("visitors"), ",");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "gid", "node_id", "left_count", "create_time", "level", "visitors" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, gid, nodeId, leftCount, createTime, level, GameUtility.convertListToString(visitors) };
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
        return "npc_node";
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

    public int getLeftCount() {
        return leftCount;
    }

    public void setLeftCount(int leftCount) {
        this.leftCount = leftCount;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void addVisitor(long userId) {
        visitors.add(userId);
    }

    public boolean isVisited(long userId) {
        return visitors.contains(userId);
    }

    public boolean needClear() {
        return Time.nowInt() - createTime / 1000 > GlobalConf.instance.getResourceNodeLifeTime();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}