package com.camelgames.doomsday.phonesvr.bean;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Verified_code extends EntryObject implements SqlObject {

    public static final String EntryTableName = "verified_code";

    private static final long serialVersionUID = 1L;

    private long id;
    private String phone;
    private String channel_user_id;
    private String verification_code;
    private long last_send_code_time;
    private int send_count;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.phone = rs.getString("phone");
        this.channel_user_id = rs.getString("channel_user_id");
        this.verification_code = rs.getString("verification_code");
        this.last_send_code_time = rs.getLong("last_send_code_time");
        this.send_count = rs.getInt("send_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "phone", "channel_user_id", "verification_code", "last_send_code_time", "send_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.phone, this.channel_user_id, this.verification_code, this.last_send_code_time, this.send_count };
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
        return new String[] { "id" };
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
        return new long[] { this.id };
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
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getChannel_user_id() {
        return channel_user_id;
    }

    public void setChannel_user_id(String channel_user_id) {
        this.channel_user_id = channel_user_id;
    }

    public String getVerification_code() {
        return verification_code;
    }

    public void setVerification_code(String verification_code) {
        this.verification_code = verification_code;
    }

    public long getLast_send_code_time() {
        return last_send_code_time;
    }

    public void setLast_send_code_time(long last_send_code_time) {
        this.last_send_code_time = last_send_code_time;
    }

    public int getSend_count() {
        return send_count;
    }

    public void setSend_count(int send_count) {
        this.send_count = send_count;
    }
}
