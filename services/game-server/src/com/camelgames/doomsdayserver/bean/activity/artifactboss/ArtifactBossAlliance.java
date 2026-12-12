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

@CacheAnnotation(prefix = "artifact_boss_alliance_")
public class ArtifactBossAlliance extends EntryObject implements SqlObject {


    private static final long serialVersionUID = -6991966772956670935L;

    public static final String EntryTableName = "artifact_boss_alliance";

    private long id;
    private long allianceId;
    private long activityId;
    private long bossWeek;
    private int fightCount;
    private List<Integer> fightCountList = Lists.newArrayList();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.activityId = rs.getLong("activity_id");
        this.bossWeek = rs.getLong("boss_week");
        this.fightCount = rs.getInt("fight_count");
        this.fightCountList = GameUtility.convertStringToList(rs.getString("fight_count_list"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "activity_id", "boss_week", "fight_count", "fight_count_list" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.activityId, this.bossWeek, this.fightCount, GameUtility.convertListToString(this.fightCountList) };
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
        return new String[] { "alliance_id" };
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
        return new long[] { this.allianceId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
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

    public void fightSucc(int count) {
        this.fightCount += count;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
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

}
