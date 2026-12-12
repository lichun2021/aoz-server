package com.camelgames.doomsdayserver.bean.chat;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class ChatBasic extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896471L;

    protected long id;
    protected long userId;
    protected int sendTime;
    protected long textId;

    protected transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.sendTime = rs.getInt("send_time");
        this.textId = rs.getLong("text_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public int getSendTime() {
        return sendTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setSendTime(int sendTime) {
        this.sendTime = sendTime;
    }

    public long getTextId() {
        return textId;
    }

    public void setTextId(long textId) {
        this.textId = textId;
    }

}
