package com.camelgames.doomsdayserver.supercarnival.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "super_carnival_war_user")
public class SuperCarnivalWarUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_carnival_war_user";

    private long id;
    private long warId;
    private long userId;
    private int serverId;
    private long allianceId;
    private long score;
    private boolean rewardBox1 = false;
    private boolean rewardBox2 = false;
    private boolean rewardBox3 = false;
    private boolean rewardBox4 = false;
    private boolean rewardBox5 = false;
    private int lastLoginTime;
    private String userName = "";
    private int cityLvl;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.allianceId = rs.getLong("alliance_id");
        this.score = rs.getLong("score");
        this.rewardBox1 = rs.getBoolean("rwd_box1");
        this.rewardBox2 = rs.getBoolean("rwd_box2");
        this.rewardBox3 = rs.getBoolean("rwd_box3");
        this.rewardBox4 = rs.getBoolean("rwd_box4");
        this.rewardBox5 = rs.getBoolean("rwd_box5");
        this.lastLoginTime = rs.getInt("last_login_time");
        this.userName = rs.getString("user_name");
        this.cityLvl = rs.getInt("city_lvl");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "server_id", "alliance_id", "score", "rwd_box1", "rwd_box2", "rwd_box3", "rwd_box4", "rwd_box5", "last_login_time", "user_name", "city_lvl" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.userId, this.serverId, this.allianceId, this.score, this.rewardBox1, this.rewardBox2, this.rewardBox3, this.rewardBox4, this.rewardBox5,
                this.lastLoginTime, this.userName, this.cityLvl };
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
        return new String[] { "war_id" };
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
        return new long[] { this.warId };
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

    public long getUserId() {
        return userId;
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

    public int getLastLoginTime() {
        return lastLoginTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    public void setLastLoginTime(int lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public boolean isRewardBox1() {
        return rewardBox1;
    }

    public boolean isRewardBox2() {
        return rewardBox2;
    }

    public boolean isRewardBox3() {
        return rewardBox3;
    }

    public boolean isRewardBox4() {
        return rewardBox4;
    }

    public boolean isRewardBox5() {
        return rewardBox5;
    }

    public void setRewardBox1(boolean rewardBox1) {
        this.rewardBox1 = rewardBox1;
    }

    public void setRewardBox2(boolean rewardBox2) {
        this.rewardBox2 = rewardBox2;
    }

    public void setRewardBox3(boolean rewardBox3) {
        this.rewardBox3 = rewardBox3;
    }

    public void setRewardBox4(boolean rewardBox4) {
        this.rewardBox4 = rewardBox4;
    }

    public void setRewardBox5(boolean rewardBox5) {
        this.rewardBox5 = rewardBox5;
    }

    public void addScore(long s) {
        this.score += s;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getCityLvl() {
        return cityLvl;
    }

    public void setCityLvl(int cityLvl) {
        this.cityLvl = cityLvl;
    }

    public boolean isLocalRealm() {
        return this.serverId == ConstantConfig.server_id;
    }

}