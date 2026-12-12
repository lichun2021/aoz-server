package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang.StringUtils;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_anti_bot_cap")
public class UserAntiBotCaptcha extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3997517650762915396L;

    public static final String EntryTableName = "user_antibot_captcha";

    private long userId;
    private String captchaToken;
    private long lastCaptchaTime; //上一次发送验证码时间
    private int count; //当天弹出的次数
    private long refreshTime;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        captchaToken = rs.getString("captcha_token");
        lastCaptchaTime = rs.getLong("last_captcha_time");
        count = rs.getInt("count");
        refreshTime = rs.getLong("refresh_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "captcha_token", "last_captcha_time", "count", "refresh_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, captchaToken, lastCaptchaTime, count, refreshTime };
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
        return new String[] { "user_id" };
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
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return userId;
    }

    public void setId(long id) {
        this.userId = id;
    }

    public String getCaptchaToken() {
        return captchaToken;
    }

    public void setCaptchaToken(String captchaToken) {
        this.captchaToken = captchaToken;
    }

    public long getLastCaptchaTime() {
        return lastCaptchaTime;
    }

    public void setLastCaptchaTime(long lastCaptchaTime) {
        this.lastCaptchaTime = lastCaptchaTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public boolean hasCaptchaToken() {
        return !StringUtils.isEmpty(captchaToken);
    }

}