package com.camelgames.doomsdayserver.bean;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

@CacheAnnotation(prefix = "b_r", timeout = 0)
public class BattleReport extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 5472601697931890530L;
    public static final String EntryTableName = "battle_report";
    protected long id;
    int startTime;
    int endTime;
    long nodeId;
    byte[] data;
    Object[] oldValues;
    final public static int NO_REPORT = 0;


    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        startTime = rs.getInt("start_time");
        endTime = rs.getInt("end_time");
        nodeId = rs.getLong("node_id");
        String dataStr = rs.getString("data");
        try {
            BASE64Decoder decoder = new BASE64Decoder();
            data = decoder.decodeBuffer(dataStr);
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
        return new String[] { "id", "start_time", "end_time", "node_id", "data" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        BASE64Encoder encoder = new BASE64Encoder();
        return new Object[] { id, startTime, endTime, nodeId, encoder.encode(data) };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        oldValues = oldColumnValue;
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

    public long getId() {
        return id * 10000 + ConstantConfig.server_id;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
    
    public long getRealId() {
        return this.id;
    }
}
