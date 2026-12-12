package com.camelgames.expeditionwarserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "expedition_war_node_base_")
public class ExpeditionWarNodeBase extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3971288553859601087L;

    public static final String EntryTableName = "expedition_war_node_base";

    private long id;
    private long nodeId;
    private long warId;
    private int gid;
    private int level;
    private long createTime = Time.nowLong();
    private int buff1; // 第一阶段buff
    private int buff2; // 第二阶段buff
    private int buff3; // 第三阶段buff

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.nodeId = rs.getLong("node_id");
        this.warId = rs.getLong("war_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.createTime = rs.getLong("create_time");
        this.buff1 = rs.getInt("buff1");
        this.buff2 = rs.getInt("buff2");
        this.buff3 = rs.getInt("buff3");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "node_id", "war_id", "gid", "level", "create_time", "buff1", "buff2", "buff3" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.nodeId, this.warId, this.gid, this.level, this.createTime, this.buff1, this.buff2, this.buff3 };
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
        return new String[] { "war_id" };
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
        return new long[] { warId };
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

    public int getBuff1() {
        return buff1;
    }

    public void setBuff1(int buff1) {
        this.buff1 = buff1;
    }

    public int getBuff2() {
        return buff2;
    }

    public void setBuff2(int buff2) {
        this.buff2 = buff2;
    }

    public int getBuff3() {
        return buff3;
    }

    public void setBuff3(int buff3) {
        this.buff3 = buff3;
    }

}