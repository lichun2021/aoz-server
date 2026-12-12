package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "user_bind_idcard")
public class UserBindIDCard extends EntryObject implements SqlObject {
    public static final int status_none = 0;
    public static final int status_yang = 1;
    public static final int status_old = 2;
    /**
     * 
     */
    private static final long serialVersionUID = -1019363755327872902L;
    private static final String entryTableName = "user_bind_idcard";
    private long id;
    private int bind; // 绑定状态 改版后1,2都表示成年, 0表示未绑定
    private int onlineTime; // 在线时常
    private int lastLoginTime;// 最后一次累计时间戳
    private String cardNumber; //
    private String name; //
    private boolean check; //
    private int notifyCount;
    private int bindTime;
    private int count;
    transient private Object[] oldColumnValue = null;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.bind = rs.getInt("bind");
        this.onlineTime = rs.getInt("online_time");
        this.lastLoginTime = rs.getInt("last_login_time");
        this.notifyCount = rs.getInt("notify_count");
        this.cardNumber = rs.getString("card_number");
        this.name = rs.getString("name");
        this.bindTime = rs.getInt("bind_time");
        this.count = rs.getInt("bind_count");
        this.check = rs.getBoolean("is_check");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "bind", "online_time", "last_login_time", "notify_count", "card_number", "name", "is_check", "bind_time", "bind_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, bind, onlineTime, lastLoginTime, notifyCount, cardNumber, name, check, bindTime, count };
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
        return entryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getBind() {
        return bind;
    }

    public void setBind(int bind) {
        this.bind = bind;
    }

    public int getOnlineTime() {
        return onlineTime;
    }

    public void setOnlineTime(int onlineTime) {
        this.onlineTime = onlineTime;
    }

    public int getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(int lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isCheck() {
        return check;
    }

    public void setCheck(boolean check) {
        this.check = check;
    }

    public int getNotifyCount() {
        return notifyCount;
    }

    public void setNotifyCount(int notifyCount) {
        this.notifyCount = notifyCount;
    }

    public int getBindTime() {
        return bindTime;
    }

    public void setBindTime(int bindTime) {
        this.bindTime = bindTime;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

}
