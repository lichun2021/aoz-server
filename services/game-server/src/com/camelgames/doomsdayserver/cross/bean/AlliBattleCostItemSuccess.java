package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_b_cost_i_s")
public class AlliBattleCostItemSuccess extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    public static String EntryTableName = "alli_battle_cost_item_success";

    private long id;
    private long serverId;
    private long recordId;
    private long costTime = Time.nowLong();
    private List<Integer> cost = Lists.newArrayList();
    private long warId;
    private long userId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.serverId = rs.getLong("server_id");
        this.recordId = rs.getLong("record_id");
        this.costTime = rs.getLong("cost_time");
        this.cost = GameUtility.convertStringToList(rs.getString("cost"), Integer.class);
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "server_id", "record_id", "cost_time", "cost", "war_id", "user_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.serverId, this.recordId, this.costTime, GameUtility.convertListToString(this.cost), this.warId, this.userId };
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
        return new String[] { "server_id" };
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
        return new long[] { this.serverId };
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

    public long getServerId() {
        return serverId;
    }

    public long getRecordId() {
        return recordId;
    }

    public long getCostTime() {
        return costTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setServerId(long serverId) {
        this.serverId = serverId;
    }

    public void setRecordId(long recordId) {
        this.recordId = recordId;
    }

    public void setCostTime(long costTime) {
        this.costTime = costTime;
    }

    public List<Integer> getCost() {
        return cost;
    }

    public long getWarId() {
        return warId;
    }

    public void setCost(List<Integer> cost) {
        this.cost = cost;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
