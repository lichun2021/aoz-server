package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

public class UserIncreasedChannel extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_increased_channel";

    private long userId;
    private long registerTime;
    private String registerChannel = "";
    private long gsTime;
    private String gsChannel = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.registerTime = rs.getLong("register_time");
        this.registerChannel = rs.getString("register_channel");
        this.gsTime = rs.getLong("gs_time");
        this.gsChannel = rs.getString("gs_channel");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "register_time", "register_channel", "gs_time", "gs_channel" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.registerTime, this.registerChannel, this.gsTime, this.gsChannel };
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
        return null;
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
        return OwnerType.None;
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

    public String getRegisterChannel() {
        return registerChannel;
    }

    public void setRegisterChannel(String registerChannel) {
        this.registerChannel = registerChannel;
    }

    public long getGsTime() {
        return gsTime;
    }

    public void setGsTime(long gsTime) {
        this.gsTime = gsTime;
    }

    public String getGsChannel() {
        return gsChannel;
    }

    public void setGsChannel(String gsChannel) {
        this.gsChannel = gsChannel;
    }

}
