package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.BanUserOperationType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "user_extend")
public class SystemBanUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 7467288922548659845L;

    public static final String EntryTableName = "system_ban_user";
    private long id;
    private long userId;
    private BanUserOperationType banType;
    private int endTime;
    private BanChatType chatType = BanChatType.All;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        int type = rs.getInt("ban_type");
        if (type == BanUserOperationType.banchat.id()) {
            banType = BanUserOperationType.banchat;
        } else if (type == BanUserOperationType.banuser.id()) {
            banType = BanUserOperationType.banuser;
        }
        endTime = rs.getInt("end_time");
        chatType = IdEnum.get(BanChatType.class, rs.getInt("ban_chat"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "ban_type", "end_time", "ban_chat" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.banType.id(), this.endTime, this.chatType.id() };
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
        return new long[] { this.userId };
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
