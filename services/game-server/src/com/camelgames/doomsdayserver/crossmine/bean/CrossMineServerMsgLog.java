package com.camelgames.doomsdayserver.crossmine.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_mine_server_msg_log")
public class CrossMineServerMsgLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "cross_mine_server_msg_log";

    private long id;
    //消息创建时间
    private long createTime;
    private String msgUUID;
    private long responseTime;

    //status=0表示还没有处理，status=1表示已经处理完成
    private int status;
    private long userId;
    private int serverId;
    private int retryCount;
    private long nextRetryTime;
    private String msgClassName;
    private byte[] msgData;

    private transient Object[] oldColumnValue;

    public final static int STATUS_NOT_FINISH = 0;
    public final static int STATUS_FINISHED = 1;
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.createTime = rs.getLong("create_time");
        this.msgUUID = rs.getString("msg_uuid");
        this.responseTime = rs.getLong("response_time");
        this.status = rs.getInt("status");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.retryCount = rs.getInt("retry_count");
        this.nextRetryTime = rs.getLong("next_retry_time");
        this.msgClassName = rs.getString("msg_class_name");
        this.msgData = rs.getBytes("msg_data");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "create_time", "msg_uuid", "response_time", "status", "user_id", "server_id", "retry_count", "next_retry_time",
                "msg_class_name", "msg_data" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.createTime, this.msgUUID, this.responseTime, this.status, this.userId, this.serverId, this.retryCount,
                this.nextRetryTime, this.msgClassName, this.msgData };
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
        return new String[] {};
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
    public String getEntryTableName() {
        return EntryTableName;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public String getMsgUUID() {
        return msgUUID;
    }

    public void setMsgUUID(String msgUUID) {
        this.msgUUID = msgUUID;
    }

    public long getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(long responseTime) {
        this.responseTime = responseTime;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public long getNextRetryTime() {
        return nextRetryTime;
    }

    public void setNextRetryTime(long nextRetryTime) {
        this.nextRetryTime = nextRetryTime;
    }

    public String getMsgClassName() {
        return msgClassName;
    }

    public void setMsgClassName(String msgClassName) {
        this.msgClassName = msgClassName;
    }

    public byte[] getMsgData() {
        return msgData;
    }

    public void setMsgData(byte[] msgData) {
        this.msgData = msgData;
    }

}
