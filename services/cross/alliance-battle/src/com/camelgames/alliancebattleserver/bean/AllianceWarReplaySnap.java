package com.camelgames.alliancebattleserver.bean;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang.StringUtils;
import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "aw_snap")
public class AllianceWarReplaySnap extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 6880014847824820730L;

    public static final String EntryTableName = "alliance_war_snap";

    private long id;
    private long warId;
    private long snapStartTime;
    private long snapEndTime;
    private ViewAlliBattleNodeContainer nodeContainer;
    private long createTime;

    private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.snapEndTime = rs.getLong("snap_end_time");
        this.snapStartTime = rs.getLong("snap_start_time");
        this.createTime = rs.getLong("create_time");
        try {
            String containerStr = rs.getString("nodes");
            if (StringUtils.isNotBlank(containerStr)) {

                JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(containerStr.getBytes()));
                nodeContainer = unpacker.read(ViewAlliBattleNodeContainer.class);
                unpacker.close();
            } else {
                nodeContainer = null;
            }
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
        return new String[] { "id", "war_id", "snap_start_time", "snap_end_time", "nodes", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, snapStartTime, snapEndTime, nodeContainer != null ? nodeContainer.toString() : "", createTime };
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
    public OwnerType getOwnerType() {
        return null;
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
        return id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getSnapStartTime() {
        return snapStartTime;
    }

    public void setSnapStartTime(long snapStartTime) {
        this.snapStartTime = snapStartTime;
    }

    public long getSnapEndTime() {
        return snapEndTime;
    }

    public void setSnapEndTime(long snapEndTime) {
        this.snapEndTime = snapEndTime;
    }

    
    
    
    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public ViewAlliBattleNodeContainer getNodeContainer() {
        return nodeContainer;
    }

    public void setNodeContainer(ViewAlliBattleNodeContainer nodeContainer) {
        this.nodeContainer = nodeContainer;
    }

}
