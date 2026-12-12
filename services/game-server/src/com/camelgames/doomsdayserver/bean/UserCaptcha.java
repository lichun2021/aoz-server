package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_cap")
public class UserCaptcha extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = -1738098996553045005L;

    public static final String EntryTableName = "user_captcha";

    private long id;
    private String captchaToken;
    private int captchaLastPushDay = 0; // 建号第几天
    private int lastCaptchaTime;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        captchaToken = rs.getString("captcha");
        captchaLastPushDay = rs.getInt("captcha_last_day");
        lastCaptchaTime = rs.getInt("last_captcha_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "captcha", "captcha_last_day", "last_captcha_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, captchaToken, captchaLastPushDay, lastCaptchaTime };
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
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCaptchaToken() {
        return captchaToken;
    }

    public void setCaptchaToken(String captchaToken) {
        this.captchaToken = captchaToken;
    }

    public int getCaptchaLastPushDay() {
        return captchaLastPushDay;
    }

    public void setCaptchaLastPushDay(int captchaLastPushDay) {
        this.captchaLastPushDay = captchaLastPushDay;
    }

    public int getLastCaptchaTime() {
        return lastCaptchaTime;
    }

    public void setLastCaptchaTime(int lastCaptchaTime) {
        this.lastCaptchaTime = lastCaptchaTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}