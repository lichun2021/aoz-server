package com.camelgames.doomsdayserver.bean.activity.artifactboss;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

/**
 * @author asus
 *
 */
@CacheAnnotation(prefix = "artifact_boss_user_")
public class ArtifactBossUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 2274774198075228915L;

    public static final String EntryTableName = "artifact_boss_user";

    private long id;
    private long userId;
    private long activityId;
    private long bossWeek;
    private int fightCount;
    private List<Integer> fightCountList = Lists.newArrayList();
    private int common;
    private int senior;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.bossWeek = rs.getLong("boss_week");
        this.fightCount = rs.getInt("fight_count");
        this.fightCountList = GameUtility.convertStringToList(rs.getString("fight_count_list"), Integer.class);
        this.common = rs.getInt("common");
        this.senior = rs.getInt("senior");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "boss_week", "fight_count", "fight_count_list", "common", "senior" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.bossWeek, this.fightCount, GameUtility.convertListToString(this.fightCountList),
                this.common, this.senior };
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
        return new String[] { "fight_count" };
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

    public long getBossWeek() {
        return bossWeek;
    }

    public void setBossWeek(long bossWeek) {
        this.bossWeek = bossWeek;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public List<Integer> getFightCountList() {
        return Lists.newArrayList(fightCountList);
    }

    public void setFightCountList(List<Integer> fightCountList) {
        this.fightCountList = fightCountList;
    }

    public void fightSucc() {
        this.fightCount += 1;
    }

    public boolean canRewardTarget(int fightCount) {
        return this.fightCount >= fightCount;
    }

    public boolean hasRewardTarget(int fightCount) {
        return this.fightCountList.contains(fightCount);
    }

    public void addRewardTarget(int fightCount) {
        this.fightCountList.add(fightCount);
    }

    public int getCommon() {
        return common;
    }

    public void setCommon(int common) {
        this.common = common;
    }

    public int getSenior() {
        return senior;
    }

    public void setSenior(int senior) {
        this.senior = senior;
    }

}
