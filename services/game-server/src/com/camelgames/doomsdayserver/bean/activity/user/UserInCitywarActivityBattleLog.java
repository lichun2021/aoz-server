package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 城内战活动的战斗记录
 */
@CacheAnnotation(prefix = "user_incity_war_act_battle_log")
public class UserInCitywarActivityBattleLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 7822925037989147539L;

    public static final transient String EntryTableName = "user_incity_war_activity_battlelog";

    protected transient Object[] oldColumnValue;

    protected long id;
    protected long activityId;
    protected long userId;
    protected int score;
    protected boolean freeFight;
    protected long createTime;
    protected String summary;
    protected float costTime;
    protected int curStage;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.score = rs.getInt("score");
        this.freeFight = rs.getBoolean("free_fight");
        this.createTime = rs.getLong("create_time");
        this.summary = rs.getString("summary");
        this.costTime = rs.getFloat("cost_time");
        this.curStage = rs.getInt("cur_stage");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "score", "free_fight", "create_time", "summary", "cost_time","cur_stage" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, score, freeFight, createTime, summary, costTime, curStage };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isFreeFight() {
        return freeFight;
    }

    public void setFreeFight(boolean freeFight) {
        this.freeFight = freeFight;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public float getCostTime() {
        return costTime;
    }

    public void setCostTime(float costTime) {
        this.costTime = costTime;
    }

    public int getCurStage() {
        return curStage;
    }

    public void setCurStage(int curStage) {
        this.curStage = curStage;
    }
}
