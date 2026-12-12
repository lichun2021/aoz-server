package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_star_user_rank")
public class CrossStarUserRank extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3241557392531025889L;
    public transient final static String EntryTableName = "cross_star_user_rank";

    private long id;
    private long userId;
    private String userName;
    private long icon;
    private long customIcon;
    private int iconBox;
    private int serverId;
    private int starId;
    private long score;
    private long score2;
    private long alliId;
    private String alliName;
    private String alliShortName;
    private int rankType;
    private int userPower;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.userName = rs.getString("user_name");
        this.icon = rs.getLong("icon");
        this.customIcon = rs.getLong("custom_icon");
        this.iconBox = rs.getInt("icon_box");
        this.serverId = rs.getInt("server_id");
        this.starId = rs.getInt("star_id");
        this.score = rs.getLong("score");
        this.score2 = rs.getLong("score2");
        this.alliId = rs.getLong("alli_id");
        this.alliName = rs.getString("alli_name");
        this.alliShortName = rs.getString("alli_short_name");
        this.rankType = rs.getInt("rank_type");
        this.userPower = rs.getInt("user_power");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "user_name", "icon", "custom_icon", "icon_box", "server_id", "star_id", "score", "score2", "alli_id", "alli_name", "alli_short_name", "rank_type", "user_power" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, userName, icon, customIcon, iconBox, serverId, starId, score, score2, alliId, alliName, alliShortName, rankType, userPower };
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
        return new String[] { "id" };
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
        return new long[] { this.id };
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getStarId() {
        return starId;
    }

    public void setStarId(int starId) {
        this.starId = starId;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public long getScore2() {
        return score2;
    }

    public void setScore2(long score2) {
        this.score2 = score2;
    }

    public long getAlliId() {
        return alliId;
    }

    public void setAlliId(long alliId) {
        this.alliId = alliId;
    }

    public String getAlliName() {
        return alliName;
    }

    public void setAlliName(String alliName) {
        this.alliName = alliName;
    }

    public String getAlliShortName() {
        return alliShortName;
    }

    public void setAlliShortName(String alliShortName) {
        this.alliShortName = alliShortName;
    }

    public long getIcon() {
        return icon;
    }

    public void setIcon(long icon) {
        this.icon = icon;
    }

    public long getCustomIcon() {
        return customIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

    public int getRankType() {
        return rankType;
    }

    public void setRankType(int rankType) {
        this.rankType = rankType;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getUserPower() {
        return userPower;
    }

    public void setUserPower(int userPower) {
        this.userPower = userPower;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
