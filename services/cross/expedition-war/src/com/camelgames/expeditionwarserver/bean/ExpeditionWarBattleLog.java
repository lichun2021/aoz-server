package com.camelgames.expeditionwarserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "ExpeditionWarBattleLog_")
public class ExpeditionWarBattleLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "expedition_war_battle_log";

    private long id;
    private long userId;
    private long warId;
    private ExpeditionWarStatus status = ExpeditionWarStatus.Fight1;
    private long woundCount;
    private long killCount;
    private long createTime = Time.nowLong();
    private int serverId;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.status = IdEnum.get(ExpeditionWarStatus.class, rs.getInt("status"));
        this.woundCount = rs.getLong("wound_count");
        this.killCount = rs.getLong("kill_count");
        this.createTime = rs.getLong("create_time");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "status", "wound_count", "kill_count", "create_time", "server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.status.id(), woundCount, killCount, this.createTime, this.serverId };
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
        return new String[] { "id" };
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

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public ExpeditionWarStatus getStatus() {
        return status;
    }

    public void setStatus(ExpeditionWarStatus status) {
        this.status = status;
    }

    public long getWoundCount() {
        return woundCount;
    }

    public void setWoundCount(long woundCount) {
        this.woundCount = woundCount;
    }

    public long getKillCount() {
        return killCount;
    }

    public void setKillCount(long killCount) {
        this.killCount = killCount;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

}