package com.camelgames.doomsdayserver.antibot.bean;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

public class BotDetectLog extends EntryObject implements SqlObject {
    long id;
    long userId;

    int serverId;

    long registerTime;

    String registerIp;

    String registerChannel;

    String registerIpCountry;

    long createTime;

    String message;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        serverId = rs.getInt("server_id");
        registerChannel = rs.getString("register_channel");
        registerTime = rs.getLong("register_time");
        registerIp = rs.getString("register_ip");
        registerIpCountry = rs.getString("register_ip_country");
        createTime = rs.getLong("create_time");
        message = rs.getString("message");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "server_id","register_channel",  "register_time", "register_ip", "register_ip_country", "create_time", "message"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, serverId, registerChannel, registerTime, registerIp, registerIpCountry, createTime, message};
    }

    @Override
    public Object[] getOldColumnValue() {
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[]{"id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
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
        return "bot_detect_log";
    }

    public long getId() {
        return id;
    }

    public void setId(long userId) {
        this.id = userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(long registerTime) {
        this.registerTime = registerTime;
    }

    public String getRegisterIp() {
        return registerIp;
    }

    public void setRegisterIp(String registerIp) {
        this.registerIp = registerIp;
    }

    public String getRegisterChannel() {
        return registerChannel;
    }

    public void setRegisterChannel(String registerChannel) {
        this.registerChannel = registerChannel;
    }

    public String getRegisterIpCountry() {
        return registerIpCountry;
    }

    public void setRegisterIpCountry(String registerIpCountry) {
        this.registerIpCountry = registerIpCountry;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    

}
