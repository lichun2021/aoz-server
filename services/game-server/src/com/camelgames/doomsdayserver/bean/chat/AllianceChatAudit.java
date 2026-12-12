package com.camelgames.doomsdayserver.bean.chat;

import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alli_chat_audit", timeout = 3600)
public class AllianceChatAudit extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896472L;
    public static final String EntryTableName = "alliance_chat_audit";
    private transient Object[] oldColumnValue;
    
    private long id;
    private long userId;
    private long atUserId;
    private long allianceId;
    private long sendTime;
    private String message;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        atUserId = rs.getLong("at_user_id");
        allianceId = rs.getLong("alliance_id");
        sendTime = rs.getLong("send_time");
        message = rs.getString("message");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "user_id", "at_user_id", "alliance_id", "send_time", "message"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, userId, atUserId, allianceId, sendTime, message};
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }
    
    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public long getAtUserId() {
        return atUserId;
    }
    
    public void setAtUserId(long id) {
        this.atUserId = id;
    }
    
    public long getAllianceId() {
        return allianceId;
    } 
    
    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }
    
    public long getSendTime() {
        return sendTime;
    }
    
    public void setSendTime(long t) {
        this.sendTime = t;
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

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
