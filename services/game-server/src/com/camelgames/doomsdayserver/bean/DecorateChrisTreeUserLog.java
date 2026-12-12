package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "decorate_chris_tree_user_log")
public class DecorateChrisTreeUserLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "decorate_chris_tree_user_log";

    private long id;

    private long userId;

    private long activityId;

    private int score;

    private int startTime;

    private int useType;

    private List<Reward> costReward = Lists.newArrayList();

    private List<Reward> reward = Lists.newArrayList();

    private List<Reward> randomReward = Lists.newArrayList();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("act_id");
        this.startTime = rs.getInt("start_time");
        this.score = rs.getInt("score");
        this.useType = rs.getInt("use_type");
        this.costReward = RewardUtil.from(rs.getString("cost_reward"));
        this.reward = RewardUtil.from(rs.getString("reward"));
        this.randomReward = RewardUtil.from(rs.getString("random_reward"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "act_id", "start_time", "score", "use_type", "cost_reward", "reward", "random_reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.startTime, this.score, this.useType, RewardUtil.to(this.costReward), RewardUtil.to(this.reward), RewardUtil.to(
                this.randomReward) };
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getUserId() {
        return userId;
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

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getUseType() {
        return useType;
    }

    public void setUseType(int useType) {
        this.useType = useType;
    }

    public List<Reward> getCostReward() {
        return costReward;
    }

    public void setCostReward(List<Reward> costReward) {
        this.costReward = costReward;
    }

    public List<Reward> getReward() {
        return reward;
    }

    public void setReward(List<Reward> reward) {
        this.reward = reward;
    }

    public List<Reward> getRandomReward() {
        return randomReward;
    }

    public void setRandomReward(List<Reward> randomReward) {
        this.randomReward = randomReward;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
