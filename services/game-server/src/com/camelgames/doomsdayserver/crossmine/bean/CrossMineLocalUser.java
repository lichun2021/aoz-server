package com.camelgames.doomsdayserver.crossmine.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "cross_mine_local_user")
public class CrossMineLocalUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "cross_mine_local_user";

    private long userId;
    //当天已经攻击的次数
    private int attackCount;

    private long createTime;

    private long refreshTime;

    //当天已经购买的次数
    private int buyCount;

    //上一次进攻消息发出的时间
    private long attackTime;

    //进攻消息的表示符，用来进行跨服务器的消息确认
    private String attackUUID;

    private long mineNodeId;

    //因为attackUUID之类的错误，导致修改attackCount的次数，主要是控制在异常情况下无限刷次数
    private int errorRecoverCount;

    public final static int MAX_ERROR_RECOVER_COUNT = 5;
    public final static long ERROR_RECOVER_TIMEOUT = 5 * Time.Minute;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.attackCount = rs.getInt("attack_count");
        this.createTime = rs.getLong("create_time");
        this.refreshTime = rs.getLong("refresh_time");
        this.buyCount = rs.getInt("buy_count");
        this.attackTime = rs.getLong("attack_time");
        this.attackUUID = rs.getString("attack_uuid");
        this.mineNodeId = rs.getLong("mine_node_id");
        this.errorRecoverCount = rs.getInt("error_recover_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "attack_count", "create_time", "refresh_time", "buy_count", "attack_time", "attack_uuid", "mine_node_id",
                "error_recover_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, attackCount, createTime, refreshTime, buyCount, attackTime, attackUUID, mineNodeId, errorRecoverCount };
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getAttackCount() {
        return attackCount;
    }

    public void setAttackCount(int attackCount) {
        this.attackCount = attackCount;
    }

    public int getFreeAttackCount(int totalFreeAttackCount) {
        return Math.max(0, totalFreeAttackCount + this.buyCount - this.attackCount);
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public int getBuyCount() {
        return buyCount;
    }

    public void setBuyCount(int buyCount) {
        this.buyCount = buyCount;
    }

    public long getAttackTime() {
        return attackTime;
    }

    public void setAttackTime(long attackTime) {
        this.attackTime = attackTime;
    }

    public String getAttackUUID() {
        return attackUUID;
    }

    public void setAttackUUID(String attackUUID) {
        this.attackUUID = attackUUID;
    }

    public long getMineNodeId() {
        return mineNodeId;
    }

    public void setMineNodeId(long mineNodeId) {
        this.mineNodeId = mineNodeId;
    }

    public int getErrorRecoverCount() {
        return errorRecoverCount;
    }

    public void setErrorRecoverCount(int errorRecoverCount) {
        this.errorRecoverCount = errorRecoverCount;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

}
