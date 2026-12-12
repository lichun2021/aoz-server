package com.camelgames.doomsdayserver.bean.supercarnival;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "super_carnival_war_battle_log")
public class SuperCarnivalWarBattleLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_carnival_war_battle_log";

    private long id;
    private long userId;
    private long warId;
    private long killCount;
    private long deadCount;
    private long atkWin;
    private long defWin;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.killCount = rs.getLong("kill_count");
        this.deadCount = rs.getLong("dead_count");
        this.atkWin = rs.getLong("atk_win");
        this.defWin = rs.getLong("def_win");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "kill_count", "dead_count", "atk_win", "def_win" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, warId, this.killCount, this.deadCount, this.atkWin, this.defWin };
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
        return new String[] { "kill_count", "dead_count", "atk_win", "def_win" };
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

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getKillCount() {
        return killCount;
    }

    public void setKillCount(long killCount) {
        this.killCount = killCount;
    }

    public long getDeadCount() {
        return deadCount;
    }

    public void setDeadCount(long deadCount) {
        this.deadCount = deadCount;
    }

    public long getAtkWin() {
        return atkWin;
    }

    public void setAtkWin(long atkWin) {
        this.atkWin = atkWin;
    }

    public long getDefWin() {
        return defWin;
    }

    public void setDefWin(long defWin) {
        this.defWin = defWin;
    }

    public void addKillCount(long addKillCount) {
        this.killCount += addKillCount;
    }

    public void addDeadCount(long addDeadCount) {
        this.deadCount += addDeadCount;
    }

    public void addAtkWin(long atkWinCnt) {
        this.atkWin += atkWinCnt;
    }

    public void addDefWin(long defWinCnt) {
        this.defWin += defWinCnt;
    }

}
