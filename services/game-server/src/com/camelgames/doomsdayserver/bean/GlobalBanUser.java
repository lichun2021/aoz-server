package com.camelgames.doomsdayserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.BanUserOperationType;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;

public class GlobalBanUser {
    private long id;
    private long userId;
    private String name;
    private BanUserOperationType banType;
    private String authKey;
    private String deviceId;
    private String ip;
    private int endTime;
    private BanChatType chatType = BanChatType.All;

    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.name = rs.getString("name");
        this.authKey = rs.getString("authKey");
        this.deviceId = rs.getString("device_id");
        this.ip = rs.getString("ip");
        banType = IdEnum.get(BanUserOperationType.class, rs.getInt("ban_type"));
        endTime = rs.getInt("end_time");
        chatType = IdEnum.get(BanChatType.class, rs.getInt("ban_chat_type"));
    }

    public BanUserOperationType getBanType() {
        return banType;
    }

    public void setBanType(BanUserOperationType banType) {
        this.banType = banType;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public BanChatType getChatType() {
        return chatType;
    }

    public void setChatType(BanChatType chatType) {
        this.chatType = chatType;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getAuthKey() {
        return authKey;
    }

    public void setAuthKey(String authKey) {
        this.authKey = authKey;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public boolean isBanIp(String ip) {
        if (this.banType == BanUserOperationType.banuser && (!StringUtils.isEmpty(this.ip) && StringUtils.equals(this.ip, ip))) {
            if (getEndTime() > Time.nowInt() || getEndTime() == 0) {
                return true;
            }
        }
        return false;
    }

    public boolean isBanAuthKey(String authKey) {
        if (this.banType == BanUserOperationType.banuser && (!StringUtils.isEmpty(this.authKey) && StringUtils.equals(this.authKey, authKey))) {
            if (getEndTime() > Time.nowInt() || getEndTime() == 0) {
                return true;
            }
        }
        return false;
    }

    public boolean isBanDeviceId(String deviceId) {
        if (this.banType == BanUserOperationType.banuser && (!StringUtils.isEmpty(this.deviceId) && StringUtils.equals(this.deviceId, deviceId))) {
            if (getEndTime() > Time.nowInt() || getEndTime() == 0) {
                return true;
            }
        }
        return false;
    }

    public boolean isBanChat(UserInfo user, BanChatType chatType) {
        if (this.banType == BanUserOperationType.banchat
                && (this.userId == user.getId() || (!StringUtils.isEmpty(this.name) && StringUtils.equals(this.name, user.getName())) || (!StringUtils.isEmpty(this.deviceId) && StringUtils.equals(
                        this.deviceId, user.getDeviceId())))) {
            if (getChatType() == BanChatType.All || getChatType() == chatType) {
                if (getEndTime() > Time.nowInt() || getEndTime() == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isBanChat(UserInfo user) {
        if (this.banType == BanUserOperationType.banchat && (this.userId == user.getId() || (!StringUtils.isEmpty(this.deviceId) && StringUtils.equals(this.deviceId, user.getDeviceId())))) {
            if (getChatType() == BanChatType.All || getChatType() == chatType) {
                if (getEndTime() > Time.nowInt() || getEndTime() == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isBanChatForver(UserInfo user) {
        if (this.banType == BanUserOperationType.banchat && (this.userId == user.getId() || (!StringUtils.isEmpty(this.deviceId) && StringUtils.equals(this.deviceId, user.getDeviceId())))) {
            if (getChatType() == BanChatType.All && getEndTime() == 0) {
                return true;
            }
        }
        return false;
    }

}
