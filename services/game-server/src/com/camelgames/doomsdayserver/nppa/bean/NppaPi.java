package com.camelgames.doomsdayserver.nppa.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "nppa_pi_")
public class NppaPi extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "nppa_pi";

    private long userId;
    private String name = "";
    private String number = "";
    private String pi = "";
    private int piStatus = -1; // 游戏内: -1:从未调过实名认证接口 0:成功 1:认证中 2:认证失败
    private int piTime; // 最后一次调用实名认证接口的时间
    private int serverId;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.name = rs.getString("name");
        this.number = rs.getString("num");
        this.pi = rs.getString("pi");
        this.piStatus = rs.getInt("pi_status");
        this.piTime = rs.getInt("pi_time");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "name", "num", "pi", "pi_status", "pi_time", "server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.name, this.number, this.pi, this.piStatus, this.piTime, this.serverId };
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
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getPi() {
        return pi;
    }

    public void setPi(String pi) {
        this.pi = pi;
    }

    public int getPiStatus() {
        return piStatus;
    }

    public void setPiStatus(int piStatus) {
        this.piStatus = piStatus;
    }

    public int getPiTime() {
        return piTime;
    }

    public void setPiTime(int piTime) {
        this.piTime = piTime;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

}