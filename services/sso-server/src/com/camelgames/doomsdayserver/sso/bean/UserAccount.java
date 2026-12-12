package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang.StringUtils;

import com.camelgames.ChannelUtil;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

public class UserAccount extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 8304761835877132135L;
    public static final long NO_ICON = -1L;
    public static final long SYS_ICON = 1L;

    long id;
    String name;
    String authKey;
    int serverId;
    long systemIcon = SYS_ICON; // 系统默认Icon
    long customIcon = NO_ICON;// 自定义Icon
    String registerDeviceId;
    String registerChannel;
    long registerTime;
    long lastLoginTime;
    String loginDeviceId;
    long allianceId;
    String channel;
    String countryCode;
    String registerIpCountry;
    String registerIp;
    String channelUserId;
    String bindChannel;
    int cityLevel;
    boolean reviewPop;
    int language;

    String channelTaiqi;
    String registerChannelTaiqi;

    @Override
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
        registerIpCountry = rs.getString("register_ip_country");
        registerIp = rs.getString("register_ip");
        bindChannel = rs.getString("bind_channel");
        if (StringUtils.isEmpty(bindChannel) && !StringUtils.isEmpty(channelUserId)) {
            bindChannel = channel;
        }
        cityLevel = rs.getInt("city_level");
        reviewPop = rs.getBoolean("review_pop");
        language = rs.getInt("language");
        registerChannel = rs.getString("register_channel");

        registerChannelTaiqi = rs.getString("register_channel_taiqi");
        channelTaiqi = rs.getString("channel_taiqi");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "auth_key", "server_id", "device_id", "system_icon", "custom_icon", "alliance_id", "channel", "ch_uid", "last_login_time", "register_time",
                "register_device_id", "country_code", "register_ip_country", "register_ip", "bind_channel", "city_level", "review_pop", "language",
                "register_channel", "channel_taiqi", "register_channel_taiqi" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, name, authKey, serverId, loginDeviceId, systemIcon, customIcon, allianceId, channel, channelUserId, lastLoginTime,
                registerTime, registerDeviceId, countryCode, registerIpCountry, registerIp, bindChannel, cityLevel, reviewPop, language, registerChannel,
                channelTaiqi, registerChannelTaiqi };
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
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return "user_account";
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

    public boolean hasAlliance() {
        return allianceId != AllianceInfo.NO_ALLIANCE;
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

    public String getRegisterIpCountry() {
        return registerIpCountry;
    }

    public void setRegisterIpCountry(String registerIpCountry) {
        this.registerIpCountry = registerIpCountry;
    }

    public String getRegisterIp() {
        return registerIp;
    }

    public void setRegisterIp(String registerIp) {
        this.registerIp = registerIp;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public String getRegisterChannel() {
        return registerChannel;
    }

    public void setRegisterChannel(String registerChannel) {
        this.registerChannel = registerChannel;
    }

    public boolean isCN() {
        return StringUtils.equals(channel, "camel_zh_ios") || StringUtils.equals(channel, "camel_cn_google") || StringUtils.equals(channel, "camel_cn_taptap") || StringUtils.equals(countryCode, "CN");
    }

    public boolean isBanShu() {
        return StringUtils.equals(channel, "camel_banshu");
    }
    
    public boolean isVNBanShu() {
        return StringUtils.equals(channel, "camel_banshu_vn");
    }
    
    public boolean isMajiaClientUser() {
        return ChannelUtil.isMaJiaChannel(registerChannel);
    }
    
    public boolean isArabClientUser() {
        return ChannelUtil.isArabChannel(channel);
    }
    
    public boolean isVN() {
        return language == 16 || StringUtils.equals(countryCode, "VN");
    }

    public String getChannelTaiqi() {
        return channelTaiqi;
    }

    public void setChannelTaiqi(String channelTaiqi) {
        this.channelTaiqi = channelTaiqi;
    }

    public String getRegisterChannelTaiqi() {
        return registerChannelTaiqi;
    }

    public void setRegisterChannelTaiqi(String registerChannelTaiqi) {
        this.registerChannelTaiqi = registerChannelTaiqi;
    }

}
