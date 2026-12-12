package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "expedition_war_flag_season_")
public class ExpeditionWarFlagSeason extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "expedition_war_flag_season";

    private long id;
    private long activityId;
    private long seasonIdx;
    private int serverId;
    private int startTip;
    private int semiTip;
    private int finalTip;
    private int top16Tip;
    private int top4Tip;
    private int top1Tip;
    private int userTip; // 赛季领主奖励
    private int realmTip; // 赛季王国奖励

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.seasonIdx = rs.getLong("season_idx");
        this.serverId = rs.getInt("server_id");
        this.startTip = rs.getInt("start_tip");
        this.semiTip = rs.getInt("semi_tip");
        this.finalTip = rs.getInt("final_tip");
        this.top16Tip = rs.getInt("top16_tip");
        this.top4Tip = rs.getInt("top4_tip");
        this.top1Tip = rs.getInt("top1_tip");
        this.userTip = rs.getInt("user_tip");
        this.realmTip = rs.getInt("realm_tip");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "season_idx", "server_id", "start_tip", "semi_tip", "final_tip", "top16_tip", "top4_tip", "top1_tip", "user_tip", "realm_tip" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.activityId, this.seasonIdx, this.serverId, this.startTip, this.semiTip, this.finalTip, this.top16Tip, this.top4Tip, this.top1Tip, this.userTip,
                this.realmTip };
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
        return new String[] { "season_idx" };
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
        return new long[] { this.seasonIdx };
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

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getStartTip() {
        return startTip;
    }

    public void setStartTip(int startTip) {
        this.startTip = startTip;
    }

    public int getSemiTip() {
        return semiTip;
    }

    public void setSemiTip(int semiTip) {
        this.semiTip = semiTip;
    }

    public int getFinalTip() {
        return finalTip;
    }

    public void setFinalTip(int finalTip) {
        this.finalTip = finalTip;
    }

    public int getTop16Tip() {
        return top16Tip;
    }

    public void setTop16Tip(int top16Tip) {
        this.top16Tip = top16Tip;
    }

    public int getTop4Tip() {
        return top4Tip;
    }

    public void setTop4Tip(int top4Tip) {
        this.top4Tip = top4Tip;
    }

    public int getTop1Tip() {
        return top1Tip;
    }

    public void setTop1Tip(int top1Tip) {
        this.top1Tip = top1Tip;
    }

    public int getUserTip() {
        return userTip;
    }

    public void setUserTip(int userTip) {
        this.userTip = userTip;
    }

    public int getRealmTip() {
        return realmTip;
    }

    public void setRealmTip(int realmTip) {
        this.realmTip = realmTip;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

}
