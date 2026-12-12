package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "expedition_war_suit_")
public class ExpeditionWarSuit extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "expedition_war_suit";

    private long id;
    private long activityId;
    private long seasonIdx;
    private int gid;
    private int level;
    private int count;
    private long userId;
    private int serverId;
    private int mailTip;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.seasonIdx = rs.getLong("season_idx");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.mailTip = rs.getInt("mail_tip");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "season_idx", "gid", "level", "count", "user_id", "server_id", "mail_tip" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.activityId, this.seasonIdx, this.gid, this.level, this.count, this.userId, this.serverId, this.mailTip };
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

    public long getActivityId() {
        return activityId;
    }

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getCount() {
        return count;
    }

    public long getUserId() {
        return userId;
    }

    public int getServerId() {
        return serverId;
    }

    public int getMailTip() {
        return mailTip;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setMailTip(int mailTip) {
        this.mailTip = mailTip;
    }

}
