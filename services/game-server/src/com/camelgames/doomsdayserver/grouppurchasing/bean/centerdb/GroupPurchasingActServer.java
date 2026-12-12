package com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "group_purchasing_server_")
public class GroupPurchasingActServer extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "group_purchasing_server";

    private long id;
    private long activityId;
    private int serverId;
    private boolean personalRankReward;
    private boolean allianceRankReward;
    private boolean serverRankReward;
    private boolean personalNoti;
    private boolean allianceNoti;
    private boolean serverNoti;
    private boolean lotteryReward;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.serverId = rs.getInt("server_id");
        this.personalRankReward = rs.getBoolean("personal_rank_reward");
        this.allianceRankReward = rs.getBoolean("alliance_rank_reward");
        this.serverRankReward = rs.getBoolean("server_rank_reward");
        this.personalNoti = rs.getBoolean("personal_noti");
        this.allianceNoti = rs.getBoolean("alliance_noti");
        this.serverNoti = rs.getBoolean("server_noti");
        this.lotteryReward = rs.getBoolean("lottery_reward");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "server_id", "personal_rank_reward", "alliance_rank_reward",
                "server_rank_reward", "personal_noti", "alliance_noti", "server_noti", "lottery_reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, activityId, serverId, personalRankReward, allianceRankReward, serverRankReward,
                personalNoti, allianceNoti, serverNoti, lotteryReward };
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

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public boolean isPersonalRankReward() {
        return personalRankReward;
    }

    public void setPersonalRankReward(boolean personalRankReward) {
        this.personalRankReward = personalRankReward;
    }

    public boolean isAllianceRankReward() {
        return allianceRankReward;
    }

    public void setAllianceRankReward(boolean allianceRankReward) {
        this.allianceRankReward = allianceRankReward;
    }

    public boolean isServerRankReward() {
        return serverRankReward;
    }

    public void setServerRankReward(boolean serverRankReward) {
        this.serverRankReward = serverRankReward;
    }

    public boolean isPersonalNoti() {
        return personalNoti;
    }

    public void setPersonalNoti(boolean personalNoti) {
        this.personalNoti = personalNoti;
    }

    public boolean isAllianceNoti() {
        return allianceNoti;
    }

    public void setAllianceNoti(boolean allianceNoti) {
        this.allianceNoti = allianceNoti;
    }

    public boolean isServerNoti() {
        return serverNoti;
    }

    public void setServerNoti(boolean serverNoti) {
        this.serverNoti = serverNoti;
    }

    public boolean isLotteryReward() {
        return lotteryReward;
    }

    public void setLotteryReward(boolean lotteryReward) {
        this.lotteryReward = lotteryReward;
    }

}
