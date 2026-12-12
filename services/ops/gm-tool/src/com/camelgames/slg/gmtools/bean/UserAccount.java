package com.camelgames.slg.gmtools.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang.StringUtils;

public class UserAccount {
    public static final long NO_ICON = -1L;
    public static final long SYS_ICON = 1L;

    long id;
    String name;
    String authKey;
    int serverId;
    long systemIcon = SYS_ICON; // 系统默认Icon
    long customIcon = NO_ICON;// 自定义Icon
    String registerDeviceId;
    long registerTime;
    long lastLoginTime;
    String loginDeviceId;
    long allianceId;
    String channel;
    String countryCode;
    String channelUserId;
    String bindChannel;
    int cityLevel;
    boolean reviewPop;
    int language;
    int flag;

    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        registerTime = rs.getLong("register_time");
        lastLoginTime = rs.getLong("last_login_time");
        name = rs.getString("name");
        authKey = rs.getString("auth_key");
        serverId = rs.getInt("server_id");
        loginDeviceId = rs.getString("device_id");
        systemIcon = rs.getLong("system_icon");
        customIcon = rs.getLong("custom_icon");
        allianceId = rs.getLong("alliance_id");
        channel = rs.getString("channel");
        registerDeviceId = rs.getString("register_device_id");
        channelUserId = rs.getString("ch_uid");
        countryCode = rs.getString("country_code");
        bindChannel = rs.getString("bind_channel");
        if (StringUtils.isEmpty(bindChannel) && !StringUtils.isEmpty(channelUserId)) {
            bindChannel = channel;
        }
        cityLevel = rs.getInt("city_level");
        reviewPop = rs.getBoolean("review_pop");
        language = rs.getInt("language");
    }

    public long getId() {
        return id;
    }

    public void setId(long userId) {
        this.id = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAuthKey() {
        return authKey;
    }

    public void setAuthKey(String authKey) {
        this.authKey = authKey;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getSystemIcon() {
        return systemIcon;
    }

    public void setSystemIcon(long systemIcon) {
        this.systemIcon = systemIcon;
    }

    public long getCustomIcon() {
        return customIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getRegisterDeviceId() {
        return registerDeviceId;
    }

    public void setRegisterDeviceId(String registerDeviceId) {
        this.registerDeviceId = registerDeviceId;
    }

    public long getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(long registerTime) {
        this.registerTime = registerTime;
    }

    public long getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(long lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public String getLoginDeviceId() {
        return loginDeviceId;
    }

    public void setLoginDeviceId(String loginDeviceId) {
        this.loginDeviceId = loginDeviceId;
    }

    public String getChannelUserId() {
        return channelUserId;
    }

    public void setChannelUserId(String channelUserId) {
        this.channelUserId = channelUserId;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getBindChannel() {
        return bindChannel;
    }

    public void setBindChannel(String bindChannel) {
        this.bindChannel = bindChannel;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public boolean isReviewPop() {
        return reviewPop;
    }

    public void setReviewPop(boolean reviewPop) {
        this.reviewPop = reviewPop;
    }

    public int getLanguage() {
        return language;
    }

    public void setLanguage(int language) {
        this.language = language;
    }

    public int getFlag() {
        return flag;
    }

    public void setFlag(int flag) {
        this.flag = flag;
    }
    
}
