package com.camelgames.doomsdayserver.bean;

import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "message_audit_log_")
public class MessageAuditCheckLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4919314426182904521L;

    public static final transient String EntryTableName = "message_audit_check_log";

    protected long id;
    protected long userId;
    protected String messageType;
    protected String message;
    protected String checkType;
    protected String checkResult;
    protected long createTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.messageType = rs.getString("message_type");
        this.message = rs.getString("message");
        this.checkType = rs.getString("check_type");
        this.checkResult = rs.getString("check_result");
        this.createTime = rs.getLong("create_time");

    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "message_type", "message", "check_type", "check_result", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, messageType, message, checkType, checkResult, createTime };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getMessage() {
        if (StringUtils.isEmpty(message)) {
            return message;
        }
        return new String(Base64.getDecoder().decode(message), Charset.forName("utf-8"));
    }

    public void setMessage(String message) {
        this.message = Base64.getEncoder().encodeToString(message.getBytes(Charset.forName("utf-8")));
    }

    public String getCheckType() {
        return checkType;
    }

    public void setCheckType(String checkType) {
        this.checkType = checkType;
    }

    public String getCheckResult() {
        return checkResult;
    }

    public void setCheckResult(String checkResult) {
        this.checkResult = checkResult;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }
}