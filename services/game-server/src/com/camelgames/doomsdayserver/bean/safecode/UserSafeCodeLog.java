package com.camelgames.doomsdayserver.bean.safecode;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "UserSafeCodeLog_")
public class UserSafeCodeLog extends EntryObject implements SqlObject {


    public static final String EntryTableName = "user_safe_code_log";
    private static final long serialVersionUID = -5796637210256449961L;

    private long id;
    private long userId;
    private String tagDesc = "";
    private String tagDevice = "";
    private String tagIp = "";
    private String tagIdfa = "";
    private String tagGoogleId = "";
    private int safeCodeId;
    private String safeCode = "";
    private String loginCode = "";
    private String safeDevice = "";
    private int createTime = Time.nowInt();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.tagDesc = rs.getString("tag_desc");
        this.tagDevice = rs.getString("tag_device");
        this.tagIp = rs.getString("tag_ip");
        this.tagIdfa = rs.getString("tag_idfa");
        this.tagGoogleId = rs.getString("tag_google_id");
        this.safeCodeId = rs.getInt("safe_code_id");
        this.safeCode = rs.getString("safe_code");
        this.loginCode = rs.getString("login_code");
        this.safeDevice = rs.getString("safe_device");
        this.createTime = rs.getInt("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "tag_desc", "tag_device", "tag_ip", "tag_idfa", "tag_google_id", "safe_code_id", "safe_code", "login_code", "safe_device", "create_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.tagDesc, this.tagDevice, this.tagIp, this.tagIdfa, this.tagGoogleId, this.safeCodeId, this.safeCode, this.loginCode, this.safeDevice,
                this.createTime};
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
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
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
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public String getTagDesc() {
        return tagDesc;
    }

    public String getTagDevice() {
        return tagDevice;
    }

    public String getTagIp() {
        return tagIp;
    }

    public String getTagIdfa() {
        return tagIdfa;
    }

    public int getSafeCodeId() {
        return safeCodeId;
    }

    public String getSafeCode() {
        return safeCode;
    }

    public String getLoginCode() {
        return loginCode;
    }

    public String getSafeDevice() {
        return safeDevice;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setTagDesc(String tagDesc) {
        this.tagDesc = tagDesc;
    }

    public void setTagDevice(String tagDevice) {
        this.tagDevice = tagDevice;
    }

    public void setTagIp(String tagIp) {
        this.tagIp = tagIp;
    }

    public void setTagIdfa(String tagIdfa) {
        this.tagIdfa = tagIdfa;
    }

    public void setSafeCodeId(int safeCodeId) {
        this.safeCodeId = safeCodeId;
    }

    public void setSafeCode(String safeCode) {
        this.safeCode = safeCode;
    }

    public void setLoginCode(String loginCode) {
        this.loginCode = loginCode;
    }

    public void setSafeDevice(String safeDevice) {
        this.safeDevice = safeDevice;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public String getTagGoogleId() {
        return tagGoogleId;
    }

    public void setTagGoogleId(String tagGoogleId) {
        this.tagGoogleId = tagGoogleId;
    }

}