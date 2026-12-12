package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "c_f_c_u_i")
public class CatchFishCrossUserInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -8248165465848427027L;
    public transient final static String EntryTableName = "catch_fish_cross_user_info";
    private transient Object[] oldColumnValue;
    
    private long id;
    private long aid;
    private long userId;
    private int groupId;
    private int serverId;
    private String userName;
    private String allianceShortName;
    private String allianceName;
    private int score;
    private long updateTime;
    // 用来校对游戏服和中心服捕鱼次数是否一样
    private int catchFishCount;
    // 正常捕鱼
    private Map<Integer, Integer> fishMap = new HashMap<>();
    // 偷鱼
    private Map<Integer, Integer> fishStealMap = new HashMap<>();
    private long icon;
    private long customIcon;
    private int iconBox;
    // 被偷鱼的次数
    private int stolenTimes;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.aid = rs.getLong("act_id");
        this.userId = rs.getLong("user_id");
        this.groupId = rs.getInt("group_id");
        this.serverId = rs.getInt("server_id");
        this.userName = rs.getString("user_name");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.allianceName = rs.getString("alliance_name");
        this.score = rs.getInt("score");
        this.updateTime = rs.getLong("update_time");
        this.catchFishCount = rs.getInt("catch_fish_count");
        this.fishMap = GameUtility.convertListStringToMap(rs.getString("fish"));
        this.fishStealMap = GameUtility.convertListStringToMap(rs.getString("fish_steal"));
        this.icon = rs.getLong("icon");
        this.customIcon = rs.getLong("custom_icon");
        this.iconBox = rs.getInt("icon_box");
        this.stolenTimes = rs.getInt("stolen_times");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "user_id", "group_id", "server_id", "user_name", "alliance_short_name", "alliance_name", "score", "update_time", "catch_fish_count", "fish", "fish_steal",
                "icon", "custom_icon", "icon_box", "stolen_times"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, aid, userId, groupId, serverId, userName, allianceShortName, allianceName, score, updateTime, catchFishCount,
                GameUtility.convertIntMapToStr(fishMap), GameUtility.convertIntMapToStr(fishStealMap),
                icon, customIcon, iconBox, stolenTimes };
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
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getAid() {
        return aid;
    }

    public void setAid(long aid) {
        this.aid = aid;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public String getAllianceName() {
        return allianceName;
    }

    public void setAllianceName(String allianceName) {
        this.allianceName = allianceName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
    
    public int addScore(int score) {
        int s = score;
        if (score < 0) {
            // 如果现有的分数不够扣，则有多少扣多少
            s = Math.min(this.score, -score);
        }
        this.score = Math.max(0, this.score + score);
        return s;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public int getCatchFishCount() {
        return catchFishCount;
    }

    public void setCatchFishCount(int catchFishCount) {
        this.catchFishCount = catchFishCount;
    }

    public Map<Integer, Integer> getFishMap() {
        return fishMap;
    }

    public void setFishMap(Map<Integer, Integer> fishMap) {
        this.fishMap = fishMap;
    }

    public Map<Integer, Integer> getFishStealMap() {
        return fishStealMap;
    }

    public void setFishStealMap(Map<Integer, Integer> fishStealMap) {
        this.fishStealMap = fishStealMap;
    }

    /**
     * 新捕获的鱼
     * 
     * @param fishMap key-fishId,val-count
     */
    private void addFishMap(Map<Integer, Integer> addFishMap, Map<Integer, Integer> fishMap) {
        addFishMap.forEach((id, cnt) -> fishMap.merge(id, cnt, Integer::sum));
    }
    
    public void addStealFish(Map<Integer, Integer> fishMap) {
        addFishMap(fishMap, this.fishStealMap);
    }
    
    public void addFish(Map<Integer, Integer> fishMap) {
        addFishMap(fishMap, this.fishMap);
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

    public int getStolenTimes() {
        return stolenTimes;
    }

    public void setStolenTimes(int stolenTimes) {
        this.stolenTimes = stolenTimes;
    }

}
