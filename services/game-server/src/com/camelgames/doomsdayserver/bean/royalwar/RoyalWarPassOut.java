package com.camelgames.doomsdayserver.bean.royalwar;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "royal_war_pass_out_")
public class RoyalWarPassOut extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "royal_war_pass_out";

    private long id;
    private long userId;
    private int serverId;
    private RoyalWarStatus status;
    private long userScore;
    private int userRank;
    private int upLimit;
    private int upState;
    private boolean rewardState;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.status = IdEnum.get(RoyalWarStatus.class, rs.getInt("status"));
        this.userScore = rs.getLong("user_score");
        this.userRank = rs.getInt("user_rank");
        this.upLimit = rs.getInt("up_limit");
        this.upState = rs.getInt("up_state");
        this.rewardState = rs.getBoolean("reward_state");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "server_id", "status", "user_score", "user_rank", "up_limit", "up_state", "reward_state"  };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.serverId, this.status.id(), this.userScore, this.userRank, this.upLimit, this.upState, this.rewardState };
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
        return new long[] { this.id };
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
        return OwnerType.None;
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

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public RoyalWarStatus getStatus() {
        return status;
    }

    public void setStatus(RoyalWarStatus status) {
        this.status = status;
    }

    public long getUserScore() {
        return userScore;
    }

    public void setUserScore(long userScore) {
        this.userScore = userScore;
    }

    public int getUpLimit() {
        return upLimit;
    }

    public void setUpLimit(int upLimit) {
        this.upLimit = upLimit;
    }

    public int getUserRank() {
        return userRank;
    }

    public void setUserRank(int userRank) {
        this.userRank = userRank;
    }

    public int getUpState() {
        return upState;
    }

    public void setUpState(int upState) {
        this.upState = upState;
    }

    public boolean isOut() {
        return upState <= 0;
    }

    public void setRewardState(boolean state) {
        this.rewardState = state;
    }

    public boolean isReward() {
        return rewardState;
    }

}
