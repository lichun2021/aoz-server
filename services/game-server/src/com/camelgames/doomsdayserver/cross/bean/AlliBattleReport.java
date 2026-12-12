package com.camelgames.doomsdayserver.cross.bean;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "a_b_r", timeout = 0)
public class AlliBattleReport extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 5472601697931890530L;

    public static final String EntryTableName = "alli_battle_report";

    private long id;
    private long warId;
    private int startTime;
    private int endTime;
    private long nodeId;
    private byte[] data;

    public final static long NO_REPORT = 0L;

    private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.startTime = rs.getInt("start_time");
        this.endTime = rs.getInt("end_time");
        this.nodeId = rs.getLong("node_id");
        String dataStr = rs.getString("data");
        try {
            this.data = new BASE64Decoder().decodeBuffer(dataStr);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "start_time", "end_time", "node_id", "data" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.startTime, this.endTime, this.nodeId, new BASE64Encoder().encode(this.data) };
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

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public long getNodeId() {
        return nodeId;
    }

    public byte[] getData() {
        return data;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
