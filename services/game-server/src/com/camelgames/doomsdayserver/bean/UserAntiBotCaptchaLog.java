package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "u_anti_bot_cap_log")
public class UserAntiBotCaptchaLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1548747486049728111L;

    public static final String EntryTableName = "user_antibot_captcha_log";

    private long id;
    private long userId;
    private String userName;
    private String eventName;
    private long eventTime;
    transient Object[] oldColumnValue;

    public static final String EVENT_KICKOUT = "kickout";
    public static final String EVENT_CHECK_SUCCESS = "checkSuccess";
    public static final String EVENT_CHECK_FAIL = "checkFail";
    public static final String EVENT_REFRESH = "refresh";
    public static final String EVENT_CREATE_TOKEN = "createToken";

    public UserAntiBotCaptchaLog() {
    }

    public UserAntiBotCaptchaLog(long userId, String userName, String eventName) {
        this.userId = userId;
        this.userName = userName;
        this.eventName = eventName;
        this.eventTime = Time.nowLong();
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        userName = rs.getString("user_name");
        eventName = rs.getString("event_name");
        eventTime = rs.getLong("event_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "user_name", "event_name", "event_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, userName, eventName, eventTime };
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public long getEventTime() {
        return eventTime;
    }

    public void setEventTime(long eventTime) {
        this.eventTime = eventTime;
    }

}