package com.camelgames.doomsdayserver.idcard.bean;

import com.camelgames.doomsdayserver.idcard.AESCipher;
import com.camelgames.doomsdayserver.idcard.service.LoggerService;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class IdentityAuth extends EntryObject implements SqlObject {

    public static final String EntryTableName = "identity_auth";

    private static final long serialVersionUID = 1L;

    public static final int status_none = 0;
    public static final int status_yang = 1;
    public static final int status_old = 2;

    private long id;
    private long userId;
    private String game;
    private String name;
    private String number;
    private String deviceId;
    private String pi;
    private long refreshTime;
    private int bindCount;
    private int bindServerId;

    private boolean isEncoded; // 是否加密处理过

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.game = rs.getString("game");
        this.name = rs.getString("name");
        this.number = rs.getString("num");
        this.deviceId = rs.getString("device_id");
        this.pi = rs.getString("pi");
        this.refreshTime = rs.getLong("bind_time");
        this.bindCount = rs.getInt("bind_count");
        this.bindServerId = rs.getInt("bind_server_id");
        this.isEncoded = rs.getBoolean("is_encode");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "game", "name", "num", "device_id", "pi", "bind_time", "bind_count", "bind_server_id", "is_encode" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.game, this.name, this.number, this.deviceId, this.pi, this.refreshTime, this.bindCount, this.bindServerId, this.isEncoded };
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String cardNumber) {
        this.number = cardNumber;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getPi() {
        return pi;
    }

    public void setPi(String pi) {
        this.pi = pi;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public int getBindCount() {
        return bindCount;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public void setBindCount(int bindCount) {
        this.bindCount = bindCount;
    }

    public int getBindServerId() {
        return bindServerId;
    }

    public void setBindServerId(int bindServerId) {
        this.bindServerId = bindServerId;
    }

    public String getGame() {
        return game;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public void setEncode(boolean encode) {
        this.isEncoded = encode;
    }

    public boolean isEncoded() {
        return isEncoded;
    }

    @SuppressWarnings("deprecation")
    public int getPassStatus() {
        String num = isEncoded ? AESCipher.decrypt(number) : number;
        if (isEncoded) {
            LoggerService.debug("IdentityAuth userId {} name {} cardNumber {} encodeName {} encodeNum {}", userId, AESCipher.decrypt(name), AESCipher.decrypt(number), name, number);
        } else {
            LoggerService.debug("IdentityAuth userId {} name {} cardNumber {}", userId, name, number);
        }
        String birthday = num.substring(6, 14);
        Date birthdate = null;
        try {
            birthdate = new SimpleDateFormat("yyyyMMdd").parse(birthday);
            int currentYear = new Date().getYear();
            if (currentYear - birthdate.getYear() >= 18) {
                return status_old;
            } else {
                return status_yang;
            }
        } catch (Exception e) {
            return status_yang;
        }
    }

}
