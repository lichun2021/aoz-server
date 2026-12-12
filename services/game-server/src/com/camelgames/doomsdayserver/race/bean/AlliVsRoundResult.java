package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "avs_round_r")
public class AlliVsRoundResult extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "allivs_round_result";

    private long id;
    private long warId;
    private long serverId;
    private long allianceId;
    private long createTime = Time.nowLong();
    private boolean win;
    private long enemyServerId;
    private String enemyFullName;
    private String enemyShortName;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.serverId = rs.getLong("server_id");
        this.allianceId = rs.getLong("alliance_id");
        this.createTime = rs.getLong("create_time");
        this.win = rs.getBoolean("win");
        this.enemyServerId = rs.getLong("enemy_server");
        this.enemyFullName = rs.getString("enemy_full");
        this.enemyShortName = rs.getString("enemy_short");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "war_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "server_id", "alliance_id", "create_time", "win", "enemy_server", "enemy_full", "enemy_short" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, serverId, allianceId, createTime, win, enemyServerId, enemyFullName, enemyShortName };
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

    public long getWarId() {
        return warId;
    }

    public long getServerId() {
        return serverId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public boolean isWin() {
        return win;
    }

    public long getEnemyServerId() {
        return enemyServerId;
    }

    public String getEnemyFullName() {
        return enemyFullName;
    }

    public String getEnemyShortName() {
        return enemyShortName;
    }

    public AlliVsRoundResult setId(long id) {
        this.id = id;
        return this;
    }

    public AlliVsRoundResult setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public AlliVsRoundResult setServerId(long serverId) {
        this.serverId = serverId;
        return this;
    }

    public AlliVsRoundResult setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public AlliVsRoundResult setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public AlliVsRoundResult setWin(boolean win) {
        this.win = win;
        return this;
    }

    public AlliVsRoundResult setEnemyServerId(long enemyServerId) {
        this.enemyServerId = enemyServerId;
        return this;
    }

    public AlliVsRoundResult setEnemyFullName(String enemyFullName) {
        this.enemyFullName = enemyFullName;
        return this;
    }

    public AlliVsRoundResult setEnemyShortName(String enemyShortName) {
        this.enemyShortName = enemyShortName;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public String enemyStr() {
        return "#" + this.enemyServerId + " (" + this.enemyShortName + ")" + this.enemyFullName;
    }

}
