package com.camelgames.doomsdayserver.bean.supercarnival;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "super_carnival_war_user_score_log")
public class SuperCarnivalWarUserScoreLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_carnival_war_user_score_log";

    private long id;
    private long warId;
    private long userId;
    private int serverId;
    private long allianceId;
    private long score;
    private int lastLoginTime;
    private String userName = "";

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.allianceId = rs.getLong("alliance_id");
        this.score = rs.getLong("score");
        this.lastLoginTime = rs.getInt("last_login_time");
        this.userName = rs.getString("user_name");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "server_id", "alliance_id", "score", "last_login_time", "user_name" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.userId, this.serverId, this.allianceId, this.score, this.lastLoginTime, this.userName };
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
        return new String[] { "score" };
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

    public long getWarId() {
        return warId;
    }

    public int getServerId() {
        return serverId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getScore() {
        return score;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void addScore(long s) {
        this.score += s;
    }

    public int getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(int lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

}
