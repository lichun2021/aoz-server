package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomWarlog;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarlog;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "tk_formation_log_")
public class ThreeKingdomFormationLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "three_kingdom_formation_log";

    private long id;
    private long actId;
    private long alliId;
    private long userId;
    private int nodeId;
    private int newNodeId;
    private int fType;
    private int setTime;
    private int itemId;
    private int itemLevel;
    private long formationUserId;// 待命部队userID >0的时候说明是从待命部队移动过来的

    private int islandId1;
    private int islandId2;

    private long userId1;// 被移动的玩家id
    private long userId2;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.alliId = rs.getLong("alli_id");
        this.userId = rs.getLong("user_id");
        this.nodeId = rs.getInt("node_id");
        this.newNodeId = rs.getInt("new_node_id");
        this.fType = rs.getInt("f_type");
        this.setTime = rs.getInt("set_time");
        this.itemId = rs.getInt("item_id");
        this.itemLevel = rs.getInt("item_level");
        this.formationUserId = rs.getLong("formation_user_id");
        this.islandId1 = rs.getInt("island_id1");
        this.islandId2 = rs.getInt("island_id2");
        this.userId1 = rs.getLong("user_id1");
        this.userId2 = rs.getLong("user_id2");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "alli_id", "user_id", "node_id", "new_node_id", "f_type", "set_time",
                "item_id", "item_level", "formation_user_id", "island_id1", "island_id2", "user_id1", "user_id2" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.actId, this.alliId, this.userId, this.nodeId, this.newNodeId, this.fType,
                this.setTime, this.itemId, this.itemLevel, this.formationUserId, this.islandId1, this.islandId2,
                this.userId1, this.userId2 };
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
        return new String[] { "alli_id" };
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
        return new long[] { this.alliId };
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

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getAlliId() {
        return alliId;
    }

    public void setAlliId(long alliId) {
        this.alliId = alliId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public int getNewNodeId() {
        return newNodeId;
    }

    public void setNewNodeId(int newNodeId) {
        this.newNodeId = newNodeId;
    }

    public int getfType() {
        return fType;
    }

    public void setfType(int fType) {
        this.fType = fType;
    }

    public int getSetTime() {
        return setTime;
    }

    public void setSetTime(int setTime) {
        this.setTime = setTime;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getItemLevel() {
        return itemLevel;
    }

    public void setItemLevel(int itemLevel) {
        this.itemLevel = itemLevel;
    }

    public long getFormationUserId() {
        return formationUserId;
    }

    public void setFormationUserId(long formationUserId) {
        this.formationUserId = formationUserId;
    }

    public int getIslandId1() {
        return islandId1;
    }

    public void setIslandId1(int islandId1) {
        this.islandId1 = islandId1;
    }

    public int getIslandId2() {
        return islandId2;
    }

    public void setIslandId2(int islandId2) {
        this.islandId2 = islandId2;
    }

    public long getUserId1() {
        return userId1;
    }

    public void setUserId1(long userId1) {
        this.userId1 = userId1;
    }

    public long getUserId2() {
        return userId2;
    }

    public void setUserId2(long userId2) {
        this.userId2 = userId2;
    }

    public ThreeKingdomFormationLog(long alliId, long actId, long userId, ThreeKingdomWarlog set) {
        this.alliId = alliId;
        this.actId = actId;
        this.userId = userId;
        this.fType = set.id();
        this.setTime = Time.nowInt();
    }

    public ThreeKingdomFormationLog() {

    }
}
