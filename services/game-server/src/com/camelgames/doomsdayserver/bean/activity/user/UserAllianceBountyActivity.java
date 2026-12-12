package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "user_alli_bounty")
public class UserAllianceBountyActivity extends UserActivityBasic {
    private static final long serialVersionUID = 6321705644673539713L;
    public static final String EntryTableName = "user_alliance_bounty";
    
    private long allianceId;
    private int allianceBoundStatus;
    private int bountyTotal;
    private int bountyMojo;
    private boolean buyAdvancedReward;
    private int dailyMissionRemain;
    private int lastUpdateMissionRemain;
    private int buyMissionCount;
    private int lastUpdateBuyMissionCount;
    private int refreshMissionCount;
    private int lastUpdateRefreshMissionCount;
    private String missions;
    private List<String> boardMissions = new ArrayList<>();
    private int lastUpdateMissionBoard;
    private String currentMission;
    private int currentValue;
    private int currentStatus;
    private int missionDeadline;
    private int missionAccepted;
    private int missionCompleted;
    private int missionOvertime;
    private int missionWaived;
    private String frees;
    private List<Integer> freeRewards = new ArrayList<>();
    private String paids;
    private List<Integer> paidRewards = new ArrayList<>();
    private String thumbs;
    private Map<Long, Integer> thumbFromUsers = new LinkedHashMap<>();
    private int thumbCount;
    private boolean guided;
    private int totalRefreshCount;
    private int totalRefreshMojo;
    private int lastUpdateTimeInt;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        allianceId = rs.getLong("alliance_id");
        allianceBoundStatus=  rs.getInt("alli_bound_status");
        bountyTotal = rs.getInt("bounty_total");
        bountyMojo = rs.getInt("bounty_mojo");
        buyAdvancedReward = rs.getBoolean("buy_advanced_reward");
        
        dailyMissionRemain = rs.getInt("daily_mission_remain");
        lastUpdateMissionRemain = rs.getInt("last_update_mission_remain");
        
        buyMissionCount = rs.getInt("buy_mission_count");
        lastUpdateBuyMissionCount = rs.getInt("last_update_buy_mission_count");
        
        refreshMissionCount = rs.getInt("refresh_mission_count");
        lastUpdateRefreshMissionCount = rs.getInt("last_update_refresh_mission_count");
        
        missions = rs.getString("board_missions");
        lastUpdateMissionBoard = rs.getInt("last_update_mission_board");
        
        currentMission = rs.getString("current_mission");
        currentValue = rs.getInt("current_value");
        currentStatus = rs.getInt("current_status");
        missionDeadline = rs.getInt("mission_deadline");
        missionAccepted = rs.getInt("mission_accepted");
        missionCompleted = rs.getInt("mission_completed");
        missionOvertime = rs.getInt("mission_overtime");
        missionWaived = rs.getInt("mission_waived");
        
        frees = rs.getString("free_rewards");
        paids = rs.getString("paid_rewards");
        thumbs = rs.getString("thumb_from_users");
        for (String s : rs.getString("board_missions").split(",")) if (s != null && !s.isEmpty()) boardMissions.add(s);
        for (String s : rs.getString("free_rewards").split(",")) if (s != null && !s.isEmpty()) freeRewards.add(Integer.parseInt(s));
        for (String s : rs.getString("paid_rewards").split(",")) if (s != null && !s.isEmpty()) paidRewards.add(Integer.parseInt(s));
        for (String s : rs.getString("thumb_from_users").split(";")) {
            if (s != null && !s.isEmpty()) {
                String[] kv = s.split(",");
                if (kv.length != 2) continue;
                thumbFromUsers.put(Long.parseLong(kv[0]), Integer.parseInt(kv[1]));
            }
        }
        thumbCount = rs.getInt("thumb_count");
        guided = rs.getBoolean("guided");
        totalRefreshCount = rs.getInt("total_refresh_count");
        totalRefreshMojo = rs.getInt("total_refresh_mojo");
        lastUpdateTimeInt = rs.getInt("last_update_time_int");
    }
    
    @Override
    protected String[] getExtraColumns() {
        return new String[] { "alliance_id", "alli_bound_status", "bounty_total", "bounty_mojo", "buy_advanced_reward", 
                "daily_mission_remain", "last_update_mission_remain", 
                "buy_mission_count", "last_update_buy_mission_count", 
                "refresh_mission_count", "last_update_refresh_mission_count", 
                "board_missions", "last_update_mission_board",
                "current_mission", "current_value", "current_status",
                "mission_deadline", "mission_accepted", "mission_completed", "mission_overtime", "mission_waived",
                "free_rewards", "paid_rewards", "thumb_from_users", "thumb_count", "guided", "total_refresh_count", "total_refresh_mojo",
                "last_update_time_int"};
    }
    
    @Override
    protected Object[] getExtraValues() {
        return new Object[] { allianceId, allianceBoundStatus, bountyTotal, bountyMojo, buyAdvancedReward, 
                dailyMissionRemain, lastUpdateMissionRemain,
                buyMissionCount, lastUpdateBuyMissionCount,
                refreshMissionCount, lastUpdateRefreshMissionCount,
                missions, lastUpdateMissionBoard,
                currentMission, currentValue, currentStatus,
                missionDeadline, missionAccepted, missionCompleted, missionOvertime, missionWaived,
                frees, paids, thumbs, thumbCount, guided, totalRefreshCount, totalRefreshMojo,
                lastUpdateTimeInt};
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getAllianceId() {
        return allianceId;
    }
    public void setAllianceId(long id) {
        allianceId = id;
    }
    
    public int getAllianceBoundStatus() {
        return allianceBoundStatus;
    }
    public void setAllianceBoundStatus(int s) {
        allianceBoundStatus = s;
    }
    
    public int getBountyTotal() {
        return bountyTotal;
    }
    public void setBountyTotal(int b) {
        lastUpdateTimeInt = Time.nowInt();
        bountyTotal = b;
    }
    
    public int getBountyMojo() {
        return bountyMojo;
    }
    public void setBountyMojo(int b) {
        bountyMojo = b;
    }
    
    public boolean getBuyAdvancedReward() {
        return buyAdvancedReward;
    } 
    public void setBuyAdvancedReward(boolean b) {
        buyAdvancedReward = b;
    }
    
    public int getDailyMissionRemain() {
        return dailyMissionRemain;
    }  
    public void setDailyMissionRemain(int c) {
        dailyMissionRemain = c;
    }
    
    public int getLastUpdateMissionRemain() {
        return lastUpdateMissionRemain;
    } 
    public void setLastUpdateMissionRemain(int t) {
        lastUpdateMissionRemain = t;
    }
    
    public int getBuyMissionCount() {
        return buyMissionCount;
    }   
    public void setBuyMissionCount(int b) {
        buyMissionCount = b;
    }
    
    public int getLastUpdateBuyMissionCount() {
        return lastUpdateBuyMissionCount;
    }   
    public void setLastUpdateBuyMissionCount(int c) {
        lastUpdateBuyMissionCount = c;
    }
    
    public int getRefreshMissionCount() {
        return refreshMissionCount;
    }  
    public void setRefreshMissionCount(int t) {
        refreshMissionCount = t;
    }
    
    public int getLastUpdateRefreshMissionCount() {
        return lastUpdateRefreshMissionCount;
    }
    public void setLastUpdateRefreshMissionCount(int c) {
        lastUpdateRefreshMissionCount = c;
    } 
    
    public List<String> getBoardMissions() {
        return boardMissions;
    }
    public void setBoardMissions(List<String> b) {
        boardMissions = b;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < boardMissions.size(); i++) {
            if (i == boardMissions.size()-1) {
                sb.append(boardMissions.get(i));
            }
            else {
                sb.append(boardMissions.get(i));
                sb.append(",");
            }
        }
        missions = sb.toString();
    }
    
    public int getLastUpdateMissionBoard() {
        return lastUpdateMissionBoard;
    }
    public void setLastUpdateMissionBoard(int t) {
        lastUpdateMissionBoard = t;
    }
    
    public String getCurrentMission() {
        return currentMission;
    }
    
    public void setCurrentMission(String c) {
        currentMission = c;
    }
    
    public int getCurrentValue() {
        return currentValue;
    }
    
    public void setCurrentValue(int c) {
        currentValue = c;
    }
    
    public int getCurrentStatus() {
        return currentStatus;
    }
    
    public void setCurrentStatus(int c) {
        currentStatus = c;
    }
    
    public int getMissionDeadline() {
        return missionDeadline;
    }
    
    public void setMissionDeadline(int t) {
        missionDeadline = t;
    }
    
    public int getMissionAccepted() {
        return missionAccepted;
    }
    
    public void setMissionAccepted(int m) {
        missionAccepted = m;
    }
    
    public int getMissionCompleted() {
        return missionCompleted;
    }
    
    public void setMissionCompleted(int m) {
        missionCompleted = m;
    }
    
    public int getMissionOvertime() {
        return missionOvertime;
    }
    
    public void setMissionOvertime(int t) {
        missionOvertime = t;
    }
    
    public int getMissionWaived() {
        return missionWaived;
    }
    
    public void setMissionWaived(int t) {
        missionWaived = t;
    }
    
    public int getTotalRefreshCount() {
        return totalRefreshCount;
    }
    
    public void setTotalRefreshCount(int c) {
        totalRefreshCount = c;
    }
    
    public int getTotalRefreshMojo() {
        return totalRefreshMojo;
    }
    
    public void setTotalRefreshMojo(int m) {
        totalRefreshMojo = m;
    }
    
    public List<Integer> getFreeRewards() {
        return freeRewards;
    }
    
    public void setFreeRewards(List<Integer> r) {
        freeRewards = r;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < freeRewards.size(); i++) {
            if (i == freeRewards.size()-1) {
                sb.append(freeRewards.get(i));
            }
            else {
                sb.append(freeRewards.get(i));
                sb.append(",");
            }
        }
        frees = sb.toString();
    }
    
    public int getFreeRewardStatus(int level) {
        if (level <= 0 || level > freeRewards.size()) {
            return GameEnums.RewardStatus.locked.id();
        }
        int status = freeRewards.get(level-1);
        if (RewardStatus.get(status) == null) {
            return GameEnums.RewardStatus.locked.id();
        }
        return status;
    }
    
    public void setFreeRewardStatus(int level, int status) {
        if (level <= 0 || level > freeRewards.size()) {
            return;
        }
        freeRewards.set(level-1, status);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < freeRewards.size(); i++) {
            if (i == freeRewards.size()-1) {
                sb.append(freeRewards.get(i));
            }
            else {
                sb.append(freeRewards.get(i));
                sb.append(",");
            }
        }
        frees = sb.toString();
    }
    
    public List<Integer> getPaidRewards() {
        return paidRewards;
    }
    
    public void setPaidRewards(List<Integer> r) {
        paidRewards = r;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < paidRewards.size(); i++) {
            if (i == paidRewards.size()-1) {
                sb.append(paidRewards.get(i));
            }
            else {
                sb.append(paidRewards.get(i));
                sb.append(",");
            }
        }
        paids = sb.toString();
    }
    
    public int getPaidRewardStatus(int level) {
        if (level <= 0 || level > paidRewards.size()) {
            return GameEnums.RewardStatus.locked.id();
        }
        int status = paidRewards.get(level-1);
        if (RewardStatus.get(status) == null) {
            return GameEnums.RewardStatus.locked.id();
        }
        return status;
    }
    
    public void setPaidRewardStatus(int level, int status) {
        if (level <= 0 || level > paidRewards.size()) {
            return;
        }
        paidRewards.set(level-1, status);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < paidRewards.size(); i++) {
            if (i == paidRewards.size()-1) {
                sb.append(paidRewards.get(i));
            }
            else {
                sb.append(paidRewards.get(i));
                sb.append(",");
            }
        }
        paids = sb.toString();
    }
    
    public Map<Long, Integer> getThumbFromUsers() {
        return thumbFromUsers;
    }
    
    public void setThumbFromUsers(Map<Long, Integer> m) {
        thumbFromUsers = m;
        StringBuilder sb = new StringBuilder();
        for (Entry<Long, Integer> kv : thumbFromUsers.entrySet()) {
            long userId = kv.getKey();
            long time = kv.getValue();
            sb.append(userId);
            sb.append(",");
            sb.append(time);
            sb.append(";");
        }
        if (!m.isEmpty()) {
            thumbs = sb.toString().substring(0, sb.length()-1);
        }
        else {
            thumbs = "";
        }
    }
    
    public int getThumbCount() {
        return thumbCount;
    }
    
    public void setThumbCount(int count) {
        this.thumbCount = count;
    }
 
    public boolean isGuided() {
        return guided;
    }
    
    public void setGuided(boolean b) {
        guided = b;
    }
    
    public int getCurrentMissionIndex() {
        if (StringUtil.isNullOrTrimEmpty(currentMission)) {
            return -1;
        }
        for (int i = 0; i < boardMissions.size(); i++) {
            if (boardMissions.get(i).compareTo(currentMission) == 0) {
                return i;
            }
        }
        return -1;
    }

    public int getLastUpdateTimeInt() {
        return lastUpdateTimeInt;
    }

    public void setLastUpdateTimeInt(int lastUpdateTimeInt) {
        this.lastUpdateTimeInt = lastUpdateTimeInt;
    }

    public int getMissionIndex(String taskId) {
        if (StringUtil.isNullOrTrimEmpty(taskId)) {
            return -1;
        }
        for (int i = 0; i < boardMissions.size(); i++) {
            if (boardMissions.get(i).compareTo(taskId) == 0) {
                return i;
            }
        }
        return -1;
    }
}
