package com.camelgames.doomsdayserver.threekingdom.bean.gamedb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.api.client.util.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

@CacheAnnotation(prefix = "tk_war_user_info_")
public class ThreeKingdomUserInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_user_info";

    private long id;
    private long userId;
    private long activityId;
    // 这个war id不做索引 仅用来判断本场战斗红点是否显示
    private long warId;
    private long continuousKillTip;
    private Set<Long> islandDestroyedTips = Sets.newHashSet();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.warId = rs.getLong("war_id");
        this.continuousKillTip = rs.getLong("continuous_kill_tip");
        this.islandDestroyedTips = GameUtility.convertStringToSet(rs.getString("island_destroyed_tip"), Long.TYPE);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "activity_id", "war_id", "continuous_kill_tip", "island_destroyed_tip"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, userId, activityId, warId, continuousKillTip, GameUtility.convertListToString(islandDestroyedTips)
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
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getContinuousKillTip() {
        return continuousKillTip;
    }

    public void setContinuousKillTip(long latestTime) {
        this.continuousKillTip = latestTime;
    }

    public Set<Long> getIslandDestroyedTips() {
        return islandDestroyedTips;
    }

    public void setIslandDestroyedTips(Set<Long> islandDestroyedTips) {
        this.islandDestroyedTips = islandDestroyedTips;
    }

    public void addIslandDestroyedTip(long tipId) {
        this.islandDestroyedTips.add(tipId);
    }
}
