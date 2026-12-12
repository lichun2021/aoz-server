package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "allivs_bet_limit")
public class AlliVsBetLimit extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "allivs_bet_limit";

    private long id;
    private long warId;
    private long userId;
    private int serverId;
    private boolean bet16;
    private boolean bet8;
    private boolean bet4;
    private boolean bet2;
    private boolean bet1;
    private long createTime = Time.nowLong();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.bet16 = rs.getBoolean("bet16");
        this.bet8 = rs.getBoolean("bet8");
        this.bet4 = rs.getBoolean("bet4");
        this.bet2 = rs.getBoolean("bet2");
        this.bet1 = rs.getBoolean("bet1");
        this.createTime = rs.getLong("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "server_id", "bet16", "bet8", "bet4", "bet2", "bet1", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, userId, serverId, bet16, bet8, bet4, bet2, bet1, createTime };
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
        return new long[] { this.warId };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public int getServerId() {
        return serverId;
    }

    public boolean isBet16() {
        return bet16;
    }

    public boolean isBet8() {
        return bet8;
    }

    public boolean isBet4() {
        return bet4;
    }

    public boolean isBet2() {
        return bet2;
    }

    public boolean isBet1() {
        return bet1;
    }

    public long getCreateTime() {
        return createTime;
    }

    public AlliVsBetLimit setId(long id) {
        this.id = id;
        return this;
    }

    public AlliVsBetLimit setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public AlliVsBetLimit setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public AlliVsBetLimit setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

    public AlliVsBetLimit setBet16(boolean bet16) {
        this.bet16 = bet16;
        return this;
    }

    public AlliVsBetLimit setBet8(boolean bet8) {
        this.bet8 = bet8;
        return this;
    }

    public AlliVsBetLimit setBet4(boolean bet4) {
        this.bet4 = bet4;
        return this;
    }

    public AlliVsBetLimit setBet2(boolean bet2) {
        this.bet2 = bet2;
        return this;
    }

    public AlliVsBetLimit setBet1(boolean bet1) {
        this.bet1 = bet1;
        return this;
    }

    public AlliVsBetLimit setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

}
