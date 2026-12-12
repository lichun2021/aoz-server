package com.camelgames.doomsdayserver.bean.activity;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "act_new_lot_state")
public class ActivityNewLotteryState extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1682792768975713323L;
    public static final transient String EntryTableName = "activity_new_lottery_state";
    private transient Object[] oldColumnValue;
    
    private long activityId;
    private boolean boxRewardSent;
    private boolean localRankSent;
    private boolean crossRankSent;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        activityId = rs.getLong("activity_id");
        boxRewardSent = rs.getBoolean("box_reward_sent");
        localRankSent = rs.getBoolean("local_rank_sent");
        crossRankSent = rs.getBoolean("cross_rank_sent");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "box_reward_sent", "local_rank_sent", "cross_rank_sent" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, boxRewardSent, localRankSent, crossRankSent };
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
        return new String[] {"activity_id"};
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
        return new long[] { activityId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.activityId = id;
    }

    @Override
    public long getEntryObjectId() {
        return activityId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long id) {
        this.activityId = id;
    }
    
    public boolean getBoxRewardSent() {
        return boxRewardSent;
    }
    
    public void setBoxRewardSent(boolean b) {
        boxRewardSent = b;
    }
    
    public boolean getLocalRankSent() {
        return localRankSent;
    }
    
    public void setLocalRankSent(boolean b) {
        localRankSent = b;
    }
    
    public boolean getCrossRankSent() {
        return crossRankSent;
    }
    
    public void setCrossRankSent(boolean b) {
        crossRankSent = b;
    }
}
