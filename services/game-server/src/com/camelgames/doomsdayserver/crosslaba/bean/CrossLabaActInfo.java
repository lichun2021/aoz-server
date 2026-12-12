package com.camelgames.doomsdayserver.crosslaba.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "cross_laba_act_info")
public class CrossLabaActInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "cross_laba_act_info";

    private long id;
    private long activityId;
    private int mojo;
    private int histroyReward;
    private long groupId;
    private int battleServerId;
    private List<Integer> serverIds = Lists.newArrayList();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.mojo = rs.getInt("mojo");
        this.histroyReward = rs.getInt("history_reward");
        this.groupId = rs.getLong("group_id");
        this.battleServerId = rs.getInt("battle_server_id");
        this.serverIds = GameUtility.convertStringToList(rs.getString("server_ids"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "mojo", "history_reward", "group_id", "battle_server_id", "server_ids" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, activityId, mojo, histroyReward, groupId, battleServerId, GameUtility.convertListToString(this.serverIds) };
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
        return new String[] { "mojo" };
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

    public long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getMojo() {
        return mojo;
    }

    public void setMojo(int mojo) {
        this.mojo = mojo;
    }

    public int getHistroyReward() {
        return histroyReward;
    }

    public void setHistroyReward(int histroyReward) {
        this.histroyReward = histroyReward;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getGroupId() {
        return groupId;
    }

    public void setGroupId(long groupId) {
        this.groupId = groupId;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public List<Integer> getServerIds() {
        return serverIds;
    }

    public void setServerIds(List<Integer> serverIds) {
        this.serverIds = serverIds;
    }

}
