package com.camelgames.doomsdayserver.bean.alliraid;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "b_fr_rec")
public class BattleFieldReplayRecord extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -3918057134543900173L;

    public static String EntryTableName = "battle_field_replay_record";

    private long id;
    private long warId;
    private int mapOffset;
    private ViewAlliBattleUpdateDataReplayRecord record;
    private long time;

    transient private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.time = rs.getLong("time");
        this.mapOffset = rs.getInt("map_offset");

        try {
            JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("record").getBytes()));
            this.record = unpacker.read(ViewAlliBattleUpdateDataReplayRecord.class);
            unpacker.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "record", "time", "map_offset" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, record.toString(), time, mapOffset };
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

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public ViewAlliBattleUpdateDataReplayRecord getRecord() {
        return record;
    }

    public void setRecord(ViewAlliBattleUpdateDataReplayRecord record) {
        this.record = record;
    }

    public int getMapOffset() {
        return mapOffset;
    }

    public void setMapOffset(int mapOffset) {
        this.mapOffset = mapOffset;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
