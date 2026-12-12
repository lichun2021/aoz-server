package com.camelgames.doomsdayserver.giveflower.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "give_flower_record")
public class GiveFlowerRecord extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1847441596453055214L;
    public static final String EntryTableName = "give_flower_record";
    private transient Object[] oldColumnValue;

    private long id;
    private long activityId;
    private int groupId;
    private long sender;
    private long receiver;
    private long sendTime;
    private int effectId;
    private int count;
    private int giveScore;

    private int noticeType;
    private boolean processed;
    private boolean isNew;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.groupId = rs.getInt("group_id");
        this.sender = rs.getLong("sender");
        this.receiver = rs.getLong("receiver");
        this.sendTime = rs.getLong("send_time");
        this.effectId = rs.getInt("effect_id");
        this.count = rs.getInt("count");
        this.giveScore = rs.getInt("give_score");
        this.noticeType = rs.getInt("notice_type");
        this.processed = rs.getBoolean("processed");
        this.isNew = rs.getBoolean("is_new");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "group_id", "sender", "receiver", "send_time", "effect_id", "count", "give_score", "notice_type", "processed", "is_new" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.activityId, this.groupId, this.sender, this.receiver, this.sendTime, this.effectId, this.count, this.giveScore, this.noticeType, this.processed, this.isNew};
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
    public String getEntryObjectIdColunm() {
        return "id";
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public long getSender() {
        return sender;
    }

    public void setSender(long sender) {
        this.sender = sender;
    }

    public long getReceiver() {
        return receiver;
    }

    public void setReceiver(long receiver) {
        this.receiver = receiver;
    }

    public long getSendTime() {
        return sendTime;
    }

    public void setSendTime(long sendTime) {
        this.sendTime = sendTime;
    }

    public int getEffectId() {
        return effectId;
    }

    public void setEffectId(int effectId) {
        this.effectId = effectId;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getGiveScore() {
        return giveScore;
    }

    public void setGiveScore(int giveScore) {
        this.giveScore = giveScore;
    }

    public int getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(int noticeType) {
        this.noticeType = noticeType;
    }

    public boolean isProcessed() {
        return processed;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
    }

    public boolean isNew() {
        return isNew;
    }

    public void setNew(boolean aNew) {
        this.isNew = aNew;
    }
}
