package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "user_platform_bind_")
public class UserPlatformBind extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_platform_bind";

    private long id;
    private long userId;
    private String userToken;
    private String bindChannel;
    private String channelUserId;
    private String publicKeyUrl;
    private String bundleId;
    private String logStr;
    private long logTime = Time.nowLong();
    private int logDate = Time.getDateId(Time.nowLong());

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.userToken = rs.getString("user_token");
        this.bindChannel = rs.getString("bind_channel");
        this.channelUserId = rs.getString("channel_user_id");
        this.publicKeyUrl = rs.getString("public_key_url");
        this.bundleId = rs.getString("bundle_id");
        this.logStr = rs.getString("log_str");
        this.logTime = rs.getLong("log_time");
        this.logDate = rs.getInt("log_date");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "user_token", "bind_channel", "channel_user_id", "public_key_url", "bundle_id", "log_str", "log_time", "log_date" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.userToken, this.bindChannel, this.channelUserId, this.publicKeyUrl, this.bundleId, this.logStr, this.logTime, this.logDate };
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
        return this.id;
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

    /**
     * private String token; private String bindChannel; private String
     * channelUserId; private String publicKeyUrl; private String bundleId;
     */

    public void setUserToken(String token) {
        this.userToken = token;
    }

    public void setBindChannel(String channel) {
        this.bindChannel = channel;
    }

    public void setChannelUserId(String channelUserId) {
        this.channelUserId = channelUserId;
    }

    public void setPublicKeyUrl(String publickeyUrl) {
        this.publicKeyUrl = publickeyUrl;
    }

    public void setBundleId(String bundleId) {
        this.bundleId = bundleId;
    }

    public String getLogStr() {
        return logStr;
    }

    public void setLogStr(String logStr) {
        this.logStr = logStr;
    }

    public long getLogTime() {
        return logTime;
    }

    public void setLogTime(long logTime) {
        this.logTime = logTime;
    }

    public int getLogDate() {
        return logDate;
    }

    public void setLogDate(int logDate) {
        this.logDate = logDate;
    }

}
