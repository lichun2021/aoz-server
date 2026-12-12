package com.camelgames.doomsdayserver.antibot.bean;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAccountSimple extends EntryObject implements SqlObject {
    long id;

    int serverId;

    String registerChannel;
    long registerTime;

    String registerIp;

    String registerIpCountry;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        serverId = rs.getInt("server_id");
        registerChannel = rs.getString("register_channel");
        registerTime = rs.getLong("register_time");
        registerIp = rs.getString("register_ip");
        registerIpCountry = rs.getString("register_ip_country");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "server_id", "register_channel", "register_time", "register_ip", "register_ip_country"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, serverId, registerChannel, registerTime, registerIp, registerIpCountry};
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

    public String getRegisterIp() {
        return registerIp;
    }

    public long getRegisterTime() {
        return registerTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public int getServerId() {
        return serverId;
    }

    public String getRegisterChannel() {
        return registerChannel;
    }

    public String getRegisterIpCountry() {
        return registerIpCountry;
    }

    @Override
    public String toString() {
        return "UserAccountSimple{" +
                "id=" + id +
                ", serverId=" + serverId +
                ", registerChannel='" + registerChannel + '\'' +
                ", registerTime=" + registerTime +
                ", registerIp='" + registerIp + '\'' +
                ", registerIpCountry='" + registerIpCountry + '\'' +
                '}';
    }
}
