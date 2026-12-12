package com.camelgames.doomsdayserver.sso.bean;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CBundleError extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -5666886612595632246L;
    private long id;
    private int timestamp;
    private String dateId;
    private String ip;
    private String channel;
    private String deviceId;
    private String deviceModel;
    private String clientVersion;
    private String errorText;
    private int type;
    private long logUserId;
    private String countryCode;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        timestamp = rs.getInt("timestamp");
        dateId = rs.getString("date_id");
        ip = rs.getString("ip");
        channel = rs.getString("channel");
        deviceId = rs.getString("device_id");
        deviceModel = rs.getString("device_model");
        clientVersion = rs.getString("client_version");
        errorText = rs.getString("error_text");
        type = rs.getInt("type");
        logUserId = rs.getLong("log_user_id");
        countryCode = rs.getString("country_code");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "timestamp", "date_id", "ip", "channel", "device_id", "device_model", "client_version", "error_text", "type", "log_user_id", "country_code" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, timestamp, dateId, ip, channel, deviceId, deviceModel, clientVersion, errorText, type, logUserId, countryCode };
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
        return new long[] { id };
    }

    @Override
    public OwnerType getOwnerType() {
        return null;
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
        return "c_bundle_error";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public String getDateId() {
        return dateId;
    }

    public void setDateId(String dateId) {
        this.dateId = dateId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public String getClientVersion() {
        return clientVersion;
    }

    public void setClientVersion(String clientVersion) {
        this.clientVersion = clientVersion;
    }

    public String getErrorText() {
        return errorText;
    }

    public void setErrorText(String errorText) {
        this.errorText = errorText;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getLogUserId() {
        return logUserId;
    }

    public void setLogUserId(long logUserId) {
        this.logUserId = logUserId;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }
}
