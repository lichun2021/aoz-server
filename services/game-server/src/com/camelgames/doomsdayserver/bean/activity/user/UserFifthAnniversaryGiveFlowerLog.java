package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "fifth_anniversary_give_flower_log")
public class UserFifthAnniversaryGiveFlowerLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 7822925037989147539L;

    public static final transient String EntryTableName = "fifth_anniversary_give_flower_log";

    protected transient Object[] oldColumnValue;

    protected long id;
    protected long activityId;
    protected int logType;
    protected long userId;
    protected long userServerId;
    protected long giveUserId;
    protected long giveUserServerId;

    protected int effectId;
    protected int count;
    protected int score;
    protected long giveTime;
    protected int flowerRank;
    protected int giveFlowerRank;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.logType = rs.getInt("log_type");
        this.userId = rs.getLong("user_id");
        this.userServerId = rs.getLong("user_server_id");
        this.giveUserId = rs.getLong("give_user_id");
        this.giveUserServerId = rs.getLong("give_user_server_id");
        this.effectId = rs.getInt("effect_id");
        this.count = rs.getInt("count");
        this.score = rs.getInt("score");
        this.giveTime = rs.getInt("give_time");
        this.flowerRank = rs.getInt("flower_rank");
        this.giveFlowerRank = rs.getInt("give_flower_rank");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "log_type", "user_id", "user_server_id", "give_user_id", "give_user_server_id", "effect_id", "count", "score", "give_time", "flower_rank", "give_flower_rank" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, activityId, logType, userId, userServerId, giveUserId, giveUserServerId, effectId, count, score, giveTime, flowerRank, giveFlowerRank };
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

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setLogType(int logType) {
        this.logType = logType;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setUserServerId(long userServerId) {
        this.userServerId = userServerId;
    }

    public void setGiveUserId(long giveUserId) {
        this.giveUserId = giveUserId;
    }

    public void setGiveUserServerId(long giveUserServerId) {
        this.giveUserServerId = giveUserServerId;
    }

    public void setEffectId(int effectId) {
        this.effectId = effectId;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setGiveTime(long giveTime) {
        this.giveTime = giveTime;
    }

    public void setFlowerRank(int flowerRank) {
        this.flowerRank = flowerRank;
    }

    public void setGiveFlowerRank(int giveFlowerRank) {
        this.giveFlowerRank = giveFlowerRank;
    }
}
