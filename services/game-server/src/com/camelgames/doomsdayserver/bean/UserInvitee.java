package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "ufbi")
public class UserInvitee extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 4452899612289376650L;

    public static final String EntryTableName = "user_invite";

    private long id;
    long userId;
    transient Object[] oldColumnValue;
    long inviteeId;
    int cityLevel;
    List<Integer> levelUpRewardIds = new ArrayList<Integer>();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        inviteeId = rs.getLong("invitee");
        cityLevel = rs.getInt("city_level");
        levelUpRewardIds = GameUtility.convertStringToList(rs.getString("level_rewards"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "invitee", "level_rewards", "city_level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, inviteeId, GameUtility.convertListToString(levelUpRewardIds), cityLevel };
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
        return new long[] { userId };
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getInviteeId() {
        return inviteeId;
    }

    public void setInviteeId(long inviteeId) {
        this.inviteeId = inviteeId;
    }

    public List<Integer> getLevelUpRewardIds() {
        return Collections.unmodifiableList(levelUpRewardIds);
    }

    public void addLevelUpRewardIds(int rewardId) {
        this.levelUpRewardIds.add(rewardId);
    }
    
    public boolean hasGotLevelUpReward(int gid) {
        return this.levelUpRewardIds.contains(gid);
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int level) {
        this.cityLevel = level;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}