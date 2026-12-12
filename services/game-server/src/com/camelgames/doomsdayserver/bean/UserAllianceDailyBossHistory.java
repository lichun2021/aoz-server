package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "user_alliance_daily_boss_history_")
public class UserAllianceDailyBossHistory extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1l;

    public static final transient String EntryTableName = "user_alliance_daily_boss_history";

    private long id;
    private long userId;
    private int bossIndex;
    private int bossId;
    private long damageHp;
    private long playBackId;
    private boolean attackerWin;
    private long createTime = Time.nowLong();

    transient private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.bossIndex = rs.getInt("boss_index");
        this.bossId = rs.getInt("boss_id");
        this.damageHp = rs.getLong("damage_hp");
        this.playBackId = rs.getLong("play_back_id");
        this.attackerWin = rs.getBoolean("attacker_win");
        this.createTime = rs.getLong("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "boss_index", "boss_id", "damage_hp", "play_back_id", "attacker_win", "create_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.bossIndex, this.bossId, this.damageHp, this.playBackId, this.attackerWin, this.createTime};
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
        return new String[]{"user_id"};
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
        return new long[]{userId};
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public int getBossIndex() {
        return bossIndex;
    }

    public void setBossIndex(int bossIndex) {
        this.bossIndex = bossIndex;
    }

    public int getBossId() {
        return bossId;
    }

    public void setBossId(int bossId) {
        this.bossId = bossId;
    }

    public long getDamageHp() {
        return damageHp;
    }

    public void setDamageHp(long damageHp) {
        this.damageHp = damageHp;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public boolean isAttackerWin() {
        return attackerWin;
    }

    public void setAttackerWin(boolean attackerWin) {
        this.attackerWin = attackerWin;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public boolean isExpire() {
        return Time.nowLong() - this.createTime >= Time.Week * 3;
    }

}