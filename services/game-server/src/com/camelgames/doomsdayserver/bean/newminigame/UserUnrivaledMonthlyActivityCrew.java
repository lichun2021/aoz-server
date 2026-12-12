package com.camelgames.doomsdayserver.bean.newminigame;

import com.camelgames.doomsdayserver.bean.activity.user.UserActivityBasic;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_unrivaled_monthly_activity_crew")
public class UserUnrivaledMonthlyActivityCrew extends UserActivityBasic {

    private static final long serialVersionUID = -1881927220847138584L;
    public static final String EntryTableName = "user_unrivaled_monthly_activity_crew";
    private int hero1Gid;
    private int hero2Gid;
    private int hero3Gid;
    private int hero4Gid;
    private boolean hero2Unlock;
    private int enhanceLevel;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.hero1Gid = rs.getInt("hero1_gid");
        this.hero2Gid = rs.getInt("hero2_gid");
        this.hero3Gid = rs.getInt("hero3_gid");
        this.hero4Gid = rs.getInt("hero4_gid");
        this.hero2Unlock = rs.getBoolean("hero2_unlock");
        this.enhanceLevel = rs.getInt("enhance_level");
    }

    @Override
    public String[] getExtraColumns() {
        return new String[] { "hero1_gid", "hero2_gid", "hero3_gid", "hero4_gid", "hero2_unlock", "enhance_level" };
    }

    @Override
    public Object[] getExtraValues() {
        return new Object[] { this.hero1Gid, this.hero2Gid, this.hero3Gid, this.hero4Gid, this.hero2Unlock, this.enhanceLevel };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public int getHero1Gid() {
        return hero1Gid;
    }

    public void setHero1Gid(int hero1Gid) {
        this.hero1Gid = hero1Gid;
    }

    public int getHero2Gid() {
        return hero2Gid;
    }

    public void setHero2Gid(int hero2Gid) {
        this.hero2Gid = hero2Gid;
    }

    public int getHero3Gid() {
        return hero3Gid;
    }

    public void setHero3Gid(int hero3Gid) {
        this.hero3Gid = hero3Gid;
    }

    public int getHero4Gid() {
        return hero4Gid;
    }

    public void setHero4Gid(int hero4Gid) {
        this.hero4Gid = hero4Gid;
    }

    public boolean isHero2Unlock() {
        return hero2Unlock;
    }

    public void setHero2Unlock(boolean hero2Unlock) {
        this.hero2Unlock = hero2Unlock;
    }

    public int getEnhanceLevel() {
        return enhanceLevel;
    }

    public void setEnhanceLevel(int enhanceLevel) {
        this.enhanceLevel = enhanceLevel;
    }
}
