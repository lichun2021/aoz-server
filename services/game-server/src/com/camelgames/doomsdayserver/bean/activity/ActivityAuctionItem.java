package com.camelgames.doomsdayserver.bean.activity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "act_auction_item")
public class ActivityAuctionItem extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3242557392531025889L;
    private static final transient String EntryTableName = "activity_auction_item";
    private long id;
    private long activityId;
    private int gid;
    private int buyoutPrice;
    private int currentPrice;
    private long currentUserId;
    private int startTime;
    private int finishTime;
    private int currentTurn;
    int rewardSend;//奖励是否已经发放1表示发放 0表示未发放
    protected List<Integer> reward = Lists.newArrayList();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.gid = rs.getInt("gid");
        this.buyoutPrice = rs.getInt("buyout_price");
        this.currentPrice = rs.getInt("current_price");
        this.currentUserId = rs.getLong("current_userid");
        this.startTime = rs.getInt("start_time");
        this.finishTime = rs.getInt("finish_time");
        this.currentTurn = rs.getInt("current_turn");
        this.rewardSend = rs.getInt("reward_send");
        this.reward = GameUtility.convertStringToList(rs.getString("reward"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "gid", "buyout_price", "current_price", "current_userid", "start_time", "finish_time", "current_turn","reward_send","reward"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, activityId, gid, buyoutPrice, currentPrice, currentUserId, startTime, finishTime, currentTurn, rewardSend,GameUtility.convertListToString(this.reward)};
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
        return new String[] { "activity_id" };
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
        return new long[] { this.activityId };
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

    public void setId(long id) {
        this.id = id;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getBuyoutPrice() {
        return buyoutPrice;
    }

    public void setBuyoutPrice(int buyoutPrice) {
        this.buyoutPrice = buyoutPrice;
    }

    public int getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(int currentPrice) {
        this.currentPrice = currentPrice;
    }

    public long getCurrentUserId() {
        return currentUserId;
    }

    public void setCurrentUserId(long currentUserId) {
        this.currentUserId = currentUserId;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }
    
    public int getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(int currentTurn) {
        this.currentTurn = currentTurn;
    }
    
    public int getRewardSend() {
        return rewardSend;
    }

    public void setRewardSend(int rewardSend) {
        this.rewardSend = rewardSend;
    }
    
    public List<Integer> getReward() {
        return reward;
    }

    public void setReward(List<Integer> reward) {
        this.reward = reward;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
