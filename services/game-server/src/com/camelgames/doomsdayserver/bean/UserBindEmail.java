package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

@CacheAnnotation(prefix = "user_bind_email_")
public class UserBindEmail extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_bind_email";

    private long userId;
    private String emailAddr = "";
    private long remindTime; // 最近一次提醒绑定的时间
    private long activeTime; // 发送绑定邮件的时间
    private long frozenTime; // 发送解绑邮件的时间
    private long rewardTime; // 领取绑定奖励时间
    private String activeEmailAddr = ""; // 发送的绑定邮箱

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        emailAddr = rs.getString("email_addr");
        remindTime = rs.getLong("remind_time");
        activeTime = rs.getLong("active_time");
        frozenTime = rs.getLong("frozen_time");
        activeEmailAddr = rs.getString("active_email_addr");
        rewardTime = rs.getLong("reward_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "email_addr", "remind_time", "active_time", "active_email_addr", "frozen_time", "reward_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.emailAddr, this.remindTime, this.activeTime, this.activeEmailAddr, this.frozenTime, this.rewardTime };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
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

    public String getEmailAddr() {
        return emailAddr;
    }

    public void setEmailAddr(String emailAddr) {
        this.emailAddr = emailAddr;
    }

    public long getRemindTime() {
        return remindTime;
    }

    public void setRemindTime(long remindTime) {
        this.remindTime = remindTime;
    }

    public long getActiveTime() {
        return activeTime;
    }

    public void setActiveTime(long activeTime) {
        this.activeTime = activeTime;
    }

    public long getFrozenTime() {
        return frozenTime;
    }

    public void setFrozenTime(long frozenTime) {
        this.frozenTime = frozenTime;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public String getActiveEmailAddr() {
        return activeEmailAddr;
    }

    public void setActiveEmailAddr(String activeEmailAddr) {
        this.activeEmailAddr = activeEmailAddr;
    }

    public boolean hasBind() {
        return !Strings.isNullOrEmpty(this.emailAddr);
    }

    public boolean hasReward() {
        return this.rewardTime > 0;
    }

    public boolean inActiveState() {
        return this.activeTime + GlobalConf.instance.getEmailActiveCD() * Time.Second >= Time.nowLong();
    }

    public int getNextActiveBindTimeLeft() {
        return (int) (Math.max(0, this.activeTime + GlobalConf.instance.getEmailBindCD() * Time.Second - Time.nowLong()) / Time.Second);
    }

    public boolean inFrozenState() {
        return this.frozenTime + GlobalConf.instance.getEmailActiveCD() * Time.Second >= Time.nowLong();
    }

    public int getNextFrozenBindTimeLeft() {
        return (int) (Math.max(0, this.frozenTime + GlobalConf.instance.getEmailBindCD() * Time.Second - Time.nowLong()) / Time.Second);
    }

}