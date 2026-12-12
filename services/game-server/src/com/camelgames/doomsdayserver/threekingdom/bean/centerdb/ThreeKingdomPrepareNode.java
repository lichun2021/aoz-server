package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;


@CacheAnnotation(prefix = "tk_pre_node_")
public class ThreeKingdomPrepareNode extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974641456762962887L;

    public static final String EntryTableName = "three_kingdom_prepare_node";

    private long id;
    private long allianceId;
    private long actId;// 索引,活动Id
    private int nodeId; // 16 * a + b + 1; a是小岛id，b是小岛上0-15的节点id 
    private long itemUserId; // 使用道具的玩家id
    private int itemId; // 使用的道具

    private transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.actId = rs.getLong("act_id");
        this.nodeId = rs.getInt("node_id");
        this.itemUserId = rs.getLong("item_user_id");
        this.itemId = rs.getInt("item_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id",  "alliance_id", "act_id", "node_id", "item_user_id", "item_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id,  this.allianceId, this.actId, this.nodeId, this.itemUserId, this.itemId };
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public void setId(long id) {
        this.id = id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public long getItemUserId() {
        return itemUserId;
    }

    public void setItemUserId(long itemUserId) {
        this.itemUserId = itemUserId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

}
