package com.camelgames.doomsdayserver.expeditionwar.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;

@CacheAnnotation(prefix = "expedition_war_prepare_game_alliance")
public class ExpeditionWarPrepareGameAlliance extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7813755260753939783L;
    public static final String EntryTableName = "expedition_war_prepare_game_alliance";

    private long id;
    private long allianceId;
    private long activityId;
    private long warId;
    private long seasonIdx;
    private long loopIdx;
    private ExpeditionEnums.ExpeditionWarType warType;
    private Map<Long, Long> donateUser;
    private Set<Long> payUser;
    private Map<Long, Long> thumbUser;
    private int score;
    private int skillUseTimeFight1;
    private int skillUseTimeFight2;
    private int skillUseTimeFight3;
    private long skillNextExpireTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.activityId = rs.getLong("activity_id");
        this.warId = rs.getLong("war_id");
        this.seasonIdx = rs.getLong("season_idx");
        this.loopIdx = rs.getLong("loop_idx");
        this.warType = IdEnum.get(ExpeditionEnums.ExpeditionWarType.class, rs.getInt("war_type"));
        this.donateUser = GameUtility.convertListStringToLongMap(rs.getString("donate_user"));
        this.payUser = GameUtility.convertStringToSet(rs.getString("pay_user"), Long.class);
        this.thumbUser = GameUtility.convertListStringToLongMap(rs.getString("thumb_user"));
        this.score = rs.getInt("score");
        this.skillUseTimeFight1 = rs.getInt("skill_use_time_fight1");
        this.skillUseTimeFight2 = rs.getInt("skill_use_time_fight2");
        this.skillUseTimeFight3 = rs.getInt("skill_use_time_fight3");
        this.skillNextExpireTime = rs.getLong("skill_next_expire_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "activity_id", "war_id", "season_idx", "loop_idx", "war_type", "donate_user", "pay_user", "thumb_user", "score", "skill_use_time_fight1", "skill_use_time_fight2", "skill_use_time_fight3", "skill_next_expire_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.activityId, this.warId, this.seasonIdx, this.loopIdx, this.warType.id(), GameUtility.convertLongMapToStr(this.donateUser), GameUtility.convertListToString(this.payUser), GameUtility.convertLongMapToStr(this.thumbUser), this.score, this.skillUseTimeFight1, this.skillUseTimeFight2, this.skillUseTimeFight3, this.skillNextExpireTime };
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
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
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {"skill_use_time"};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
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

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public long getLoopIdx() {
        return loopIdx;
    }

    public void setLoopIdx(long loopIdx) {
        this.loopIdx = loopIdx;
    }

    public ExpeditionEnums.ExpeditionWarType getWarType() {
        return warType;
    }

    public void setWarType(ExpeditionEnums.ExpeditionWarType warType) {
        this.warType = warType;
    }

    public Map<Long, Long> getDonateUser() {
        return donateUser;
    }

    public void setDonateUser(Map<Long, Long> donateUser) {
        this.donateUser = donateUser;
    }

    public Map<Long, Long> getThumbUser() {
        return thumbUser;
    }

    public void setThumbUser(Map<Long, Long> thumbUser) {
        this.thumbUser = thumbUser;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getSkillUseTimeFight1() {
        return skillUseTimeFight1;
    }

    public void setSkillUseTimeFight1(int skillUseTimeFight1) {
        this.skillUseTimeFight1 = skillUseTimeFight1;
    }

    public int getSkillUseTimeFight2() {
        return skillUseTimeFight2;
    }

    public void setSkillUseTimeFight2(int skillUseTimeFight2) {
        this.skillUseTimeFight2 = skillUseTimeFight2;
    }

    public int getSkillUseTimeFight3() {
        return skillUseTimeFight3;
    }

    public void setSkillUseTimeFight3(int skillUseTimeFight3) {
        this.skillUseTimeFight3 = skillUseTimeFight3;
    }

    public int getSkillUseTime(ExpeditionEnums.ExpeditionWarStatus status) {
        switch (status) {
            case Fight1:
                return skillUseTimeFight1;
            case Fight2:
                return skillUseTimeFight2;
            case Fight3:
                return skillUseTimeFight3;
        }
        return 0;
    }

    public void addSkillUseTime(ExpeditionEnums.ExpeditionWarStatus status) {
        switch (status) {
            case Fight1:
                this.skillUseTimeFight1 += 1;
                break;
            case Fight2:
                this.skillUseTimeFight2 += 1;
                break;
            case Fight3:
                this.skillUseTimeFight3 += 1;
                break;
        }
    }

    public Set<Long> getPayUser() {
        return payUser;
    }

    public void setPayUser(Set<Long> payUser) {
        this.payUser = payUser;
    }

    public long getSkillNextExpireTime() {
        return skillNextExpireTime;
    }

    public void setSkillNextExpireTime(long skillNextExpireTime) {
        this.skillNextExpireTime = skillNextExpireTime;
    }

    public void addDonateUser(long userId, long score) {
        if (this.donateUser.containsKey(userId)) {
            this.donateUser.put(userId, this.donateUser.get(userId) + score);
        } else {
            this.donateUser.put(userId, score);
        }
    }

    public void addScore(int score) {
        this.score += score;
    }

    public void addPayUser(long userId) {
        this.payUser.add(userId);
    }
}
