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

@CacheAnnotation(prefix = "ufbii")
public class UserInviteInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 4452899612289376650L;

    public static final String EntryTableName = "user_invite_info";

    long userId;
    transient Object[] oldColumnValue;
    long invitor = UserInfo.NO_USER;
    List<Integer> inviteeRewardIds = new ArrayList<Integer>();
    boolean getLevelReward;
    String inviteShorterUrl;
    long createShorterUrlTime;
    boolean isPopTransServer;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        invitor = rs.getLong("invitor");
        inviteeRewardIds = GameUtility.convertStringToList(rs.getString("invitee_rewards"), Integer.class);
        getLevelReward = rs.getBoolean("get_level_reward");
        inviteShorterUrl = rs.getString("invite_shorter_url");
        createShorterUrlTime = rs.getLong("create_shorter_url_time");
        isPopTransServer = rs.getBoolean("is_pop_trans_server");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "invitor", "invitee_rewards", "get_level_reward","invite_shorter_url","create_shorter_url_time","is_pop_trans_server" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, invitor, GameUtility.convertListToString(inviteeRewardIds), getLevelReward,inviteShorterUrl,createShorterUrlTime,isPopTransServer};
        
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long userId) {
        this.userId = userId;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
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

    public long getInvitor() {
        return invitor;
    }

    public void setInvitor(long invitor) {
        this.invitor = invitor;
    }

    public List<Integer> getInviteeRewardIds() {
        return Collections.unmodifiableList(inviteeRewardIds);
    }

    public void addInviteeRewardIds(int id) {
        inviteeRewardIds.add(id);
    }

    public boolean isGetLevelReward() {
        return getLevelReward;
    }

    public void setGetLevelReward(boolean getLevelReward) {
        this.getLevelReward = getLevelReward;
    }

    public String getInviteShorterUrl() {
        return inviteShorterUrl;
    }

    public void setInviteShorterUrl(String inviteShorterUrl) {
        this.inviteShorterUrl = inviteShorterUrl;
    }

    public long getCreateShorterUrlTime() {
        return createShorterUrlTime;
    }

    public void setCreateShorterUrlTime(long createShorterUrlTime) {
        this.createShorterUrlTime = createShorterUrlTime;
    }

    public boolean isPopTransServer() {
        return isPopTransServer;
    }

    public void setPopTransServer(boolean isPopTransServer) {
        this.isPopTransServer = isPopTransServer;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}