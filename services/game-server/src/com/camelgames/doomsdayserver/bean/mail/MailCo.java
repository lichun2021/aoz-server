package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "m_c")
public class MailCo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -2851543003641161353L;

    public static final String EntryTableName = "mail_co";

    private long id;

    protected long userId;

    private MailType mailType;

    private int sendTime = Time.nowInt();

    private boolean canReward = false;
    
    private int collect;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.mailType = IdEnum.get(MailType.class, rs.getInt("mail_type"));
        this.canReward = rs.getBoolean("can_reward");
        this.sendTime = rs.getInt("send_time");
        this.collect = rs.getInt("collect");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "mail_type", "can_reward", "send_time","collect"  };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.mailType.id(), this.canReward, this.sendTime, this.collect};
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

    public long getId() {
        return id;
    }

    public MailCo setId(long id) {
        this.id = id;
        return this;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public MailType getMailType() {
        return mailType;
    }

    public MailCo setMailType(MailType mailType) {
        this.mailType = mailType;
        return this;
    }

    public boolean isCanReward() {
        return canReward;
    }

    public void setCanReward(boolean canReward) {
        this.canReward = canReward;
    }

    public int getSendTime() {
        return sendTime;
    }

    public void setSendTime(int sendTime) {
        this.sendTime = sendTime;
    }
    
    public int getCollect() {
        return collect;
    }

    public void setCollect(int collect) {
        this.collect = collect;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
