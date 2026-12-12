package com.camelgames.doomsdayserver.unrivaledMonthly.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "unrivaled_monthly_record")
public class UnrivaledMonthlyRecord extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -2416264940213858168L;
    public static final String EntryTableName = "unrivaled_monthly_record";
    private transient Object[] oldColumnValue;
    private long id;
    private long userId;
    private long activityId;
    private int groupId;
    private int rankScore;
    private int hero1Gid;
    private int hero1SkinGid;
    private int hero2Gid;
    private int hero2SkinGid;
    private int hero3Gid;
    private int hero3SkinGid;
    private int hero4Gid;
    private int hero4SkinGid;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.groupId = rs.getInt("group_id");
        this.rankScore = rs.getInt("rank_score");
        this.hero1Gid = rs.getInt("hero1_gid");
        this.hero1SkinGid = rs.getInt("hero1_skin_gid");
        this.hero2Gid = rs.getInt("hero2_gid");
        this.hero2SkinGid = rs.getInt("hero2_skin_gid");
        this.hero3Gid = rs.getInt("hero3_gid");
        this.hero3SkinGid = rs.getInt("hero3_skin_gid");
        this.hero4Gid = rs.getInt("hero4_gid");
        this.hero4SkinGid = rs.getInt("hero4_skin_gid");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "group_id", "rank_score", "hero1_gid", "hero1_skin_gid", "hero2_gid", "hero2_skin_gid"
                , "hero3_gid", "hero3_skin_gid", "hero4_gid", "hero4_skin_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.groupId, this.rankScore, this.hero1Gid, this.hero1SkinGid, this.hero2Gid, this.hero2SkinGid,
            this.hero3Gid, this.hero3SkinGid, this.hero4Gid, this.hero4SkinGid };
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
    public String getEntryObjectIdColunm() {
        return "id";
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
        return new String[] { "flower_score", "give_flower_score" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getRankScore() {
        return rankScore;
    }

    public void setRankScore(int rankScore) {
        this.rankScore = rankScore;
    }

    public int getHero1Gid() {
        return hero1Gid;
    }

    public void setHero1Gid(int hero1Gid) {
        this.hero1Gid = hero1Gid;
    }

    public int getHero1SkinGid() {
        return hero1SkinGid;
    }

    public void setHero1SkinGid(int hero1SkinGid) {
        this.hero1SkinGid = hero1SkinGid;
    }

    public int getHero2Gid() {
        return hero2Gid;
    }

    public void setHero2Gid(int hero2Gid) {
        this.hero2Gid = hero2Gid;
    }

    public int getHero2SkinGid() {
        return hero2SkinGid;
    }

    public void setHero2SkinGid(int hero2SkinGid) {
        this.hero2SkinGid = hero2SkinGid;
    }

    public int getHero3Gid() {
        return hero3Gid;
    }

    public void setHero3Gid(int hero3Gid) {
        this.hero3Gid = hero3Gid;
    }

    public int getHero3SkinGid() {
        return hero3SkinGid;
    }

    public void setHero3SkinGid(int hero3SkinGid) {
        this.hero3SkinGid = hero3SkinGid;
    }

    public int getHero4Gid() {
        return hero4Gid;
    }

    public void setHero4Gid(int hero4Gid) {
        this.hero4Gid = hero4Gid;
    }

    public int getHero4SkinGid() {
        return hero4SkinGid;
    }

    public void setHero4SkinGid(int hero4SkinGid) {
        this.hero4SkinGid = hero4SkinGid;
    }
}
