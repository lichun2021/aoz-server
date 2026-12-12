package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserGmMessage;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "u_gm_m")
public class UserGmMessage extends EntryObject implements SqlObject {

    private static final long serialVersionUID = - 1L;
    private static final String EntryTableName = "user_gm_message";

    long id;
    long userId;
    long sendTime;
    int gm;//1代表gm发言 0表示是玩家发言
    int read;//是否已读 1是已读
    String message;
    boolean flash;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        sendTime = rs.getLong("send_time");
        gm = rs.getInt("gm");
        read = rs.getInt("is_read");
        message = rs.getString("message");
        flash = rs.getBoolean("flash");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "send_time", "gm", "is_read", "message", "flash" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sendTime, gm, read, message, flash };
    }

    transient private Object[] oldColumnValue = null;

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
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getSendTime() {
        return sendTime;
    }

    public void setSendTime(long sendTime) {
        this.sendTime = sendTime;
    }

    public int getGm() {
        return gm;
    }

    public void setGm(int gm) {
        this.gm = gm;
    }

    public int getRead() {
        return read;
    }

    public void setRead(int read) {
        this.read = read;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isFlash() {
        return flash;
    }

    public void setFlash(boolean flash) {
        this.flash = flash;
    }

    public ViewUserGmMessage toView() {
        ViewUserGmMessage viewMsg = new ViewUserGmMessage();
        viewMsg.id = this.id;
        viewMsg.gm = this.gm;
        if (this.gm == 0) {
            viewMsg.message = BadWordManager.instance.removeInvalidWords(this.userId, GameUtility.decodeStr(this.message));
        } else {
            viewMsg.message = GameUtility.decodeStr(this.message);
        }
        viewMsg.read = this.read;
        viewMsg.sendTime = this.sendTime;
        viewMsg.flash = this.flash;

        return viewMsg;
    }
}
