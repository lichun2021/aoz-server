package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_update_version_act")
public class UserUpdateVersionActivity extends UserActivityBasic {

    private static final long serialVersionUID = 6221468845551215235L;

    public static final String EntryTableName = "user_update_version_activity";
    
    private String versionInfo;
    private long rewardTime;
    // 0:未更新,1:可领奖,2:已领奖
    private int rewardState;

    public String getVersionInfo() {
        return versionInfo;
    }

    public void setVersionInfo(String versionInfo) {
        this.versionInfo = versionInfo;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public int getRewardState() {
        return rewardState;
    }

    public void setRewardState(int rewardState) {
        this.rewardState = rewardState;
    }

    @Override
    public String toString() {
        return id + "`" + userId + "`" + activityId + "`" + enterTime + "`" + versionInfo + "`" + rewardTime + "`" + rewardState;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        versionInfo = rs.getString("version_info");
        rewardTime = rs.getLong("reward_time");
        rewardState = rs.getInt("reward_state");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] {"version_info", "reward_time", "reward_state"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] {versionInfo, rewardTime, rewardState};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
