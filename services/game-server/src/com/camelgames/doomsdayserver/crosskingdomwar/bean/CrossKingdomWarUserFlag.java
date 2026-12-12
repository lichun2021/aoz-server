package com.camelgames.doomsdayserver.crosskingdomwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "cr_kwu_flag")
public class CrossKingdomWarUserFlag extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_kingdom_war_user_flag";

    private long id;
    private long userId;
    private long warId;
    private long allianceId;
    private long createTime = Time.nowInt();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.createTime = rs.getInt("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "alliance_id", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, warId, allianceId, createTime };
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
        return new String[] { "user_id" };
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
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getWarId() {
        return warId;
    }

    public long getUserId() {
        return userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public CrossKingdomWarUserFlag setId(long id) {
        this.id = id;
        return this;
    }

    public CrossKingdomWarUserFlag setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public CrossKingdomWarUserFlag setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public CrossKingdomWarUserFlag setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public CrossKingdomWarUserFlag setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

}
