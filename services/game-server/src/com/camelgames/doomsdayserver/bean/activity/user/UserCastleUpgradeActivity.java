package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "UserCastleUpgradeActivity_")
public class UserCastleUpgradeActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_castle_upgrade_activity";

    private int curLvl;
    private int tarLvl;
    private long startTime;
    private long endTime;
    private long rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.curLvl = rs.getInt("cur_lvl");
        this.tarLvl = rs.getInt("tar_lvl");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.rewardTime = rs.getLong("reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "cur_lvl", "tar_lvl", "start_time", "end_time", "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.curLvl, this.tarLvl, this.startTime, this.endTime, this.rewardTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public boolean isTimeValid() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }

    public boolean hasReward() {
        return this.rewardTime > 0;
    }

    public boolean canReward() {
        return this.tarLvl <= this.curLvl;
    }

    public int getCurLvl() {
        return curLvl;
    }

    public void setCurLvl(int curLvl) {
        this.curLvl = curLvl;
    }

    public int getTarLvl() {
        return tarLvl;
    }

    public void setTarLvl(int tarLvl) {
        this.tarLvl = tarLvl;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

}
