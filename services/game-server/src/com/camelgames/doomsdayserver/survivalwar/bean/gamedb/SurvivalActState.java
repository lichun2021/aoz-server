package com.camelgames.doomsdayserver.survivalwar.bean.gamedb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

@CacheAnnotation(prefix = "sw_act_state_")
public class SurvivalActState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5421003236844878636L;
    private static final String EntryTableName = "survival_act_state";

    private long id;
    private long activityId;
    private int serverId;
    private Set<Integer> payStageReward = Sets.newHashSet();
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.serverId = rs.getInt("server_id");
        this.payStageReward = GameUtility.convertStringToSet(rs.getString("pay_stage_reward"), Integer.TYPE);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "activity_id", "server_id", "pay_stage_reward"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, activityId, serverId, GameUtility.convertListToString(this.payStageReward)
        };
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] {this.activityId};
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

    public long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void addPayStageReward(int roundId) {
        payStageReward.add(roundId);
    }

    public Set<Integer> getPayStageReward() {
        return payStageReward;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
