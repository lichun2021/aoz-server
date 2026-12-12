package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_o_s_act_star")
public class UserOpenServerActivityStar extends UserActivityBasic {
    private static final long serialVersionUID = -7850917960550868347L;

    public static final String EntryTableName = "user_open_server_activity_star";

    private int gid;
    private int level;
    private int target;
    private int rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.target = rs.getInt("target");
        this.rewardTime = rs.getInt("reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "gid", "level", "target", "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.gid, this.level, this.target, this.rewardTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getTarget() {
        return target;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setTarget(int target) {
        this.target = target;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean isFinish() {
        return this.rewardTime > 0;
    }

}
