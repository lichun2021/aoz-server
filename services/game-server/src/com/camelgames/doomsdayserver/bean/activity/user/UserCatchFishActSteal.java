package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishStealRecord;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_c_fish_a_s")
public class UserCatchFishActSteal extends UserActivityBasic {

    private static final long serialVersionUID = -8582745058523440838L;

    public static final String EntryTableName = "user_catch_fish_act_steal";

    // 偷鱼的玩家
    private long stealUserId;
    // 偷鱼玩家的角色名
    private String stealName;
    // 偷鱼玩家的联盟缩写名
    private String stealAlliShortName;
    // 偷鱼玩家的联盟
    private String stealAlliName;
    // 偷鱼玩家的服务器
    private int stealServerId;
    // 被偷的积分
    private int score;
    // 被偷鱼的数量
    private int fishNum;
    // 被偷鱼的时间
    private long stealTime;
    
    @Override
    public String toString() {
        return id + "," + userId + "," + activityId + "," + stealServerId + "," + stealAlliShortName + "," + stealUserId
                  + "," + stealName + "," + score + "," + fishNum + "," + stealTime;
    }
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        stealUserId = rs.getLong("steal_user_id");
        stealName = rs.getString("steal_name");
        stealAlliShortName = rs.getString("steal_alli_short_name");
        stealAlliName = rs.getString("steal_alli_name");
        stealServerId = rs.getInt("steal_server_id");
        score = rs.getInt("score");
        fishNum = rs.getInt("fish_num");
        stealTime = rs.getLong("steal_time");
    }
    
    public long getStealUserId() {
        return stealUserId;
    }

    public void setStealUserId(long stealUserId) {
        this.stealUserId = stealUserId;
    }

    public String getStealName() {
        return stealName;
    }

    public void setStealName(String stealName) {
        this.stealName = stealName;
    }

    public String getStealAlliShortName() {
        return stealAlliShortName;
    }

    public void setStealAlliShortName(String stealAlliShortName) {
        this.stealAlliShortName = stealAlliShortName;
    }

    public String getStealAlliName() {
        return stealAlliName;
    }

    public void setStealAlliName(String stealAlliName) {
        this.stealAlliName = stealAlliName;
    }

    public int getStealServerId() {
        return stealServerId;
    }

    public void setStealServerId(int stealServerId) {
        this.stealServerId = stealServerId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getFishNum() {
        return fishNum;
    }

    public void setFishNum(int fishNum) {
        this.fishNum = fishNum;
    }

    public long getStealTime() {
        return stealTime;
    }

    public void setStealTime(long stealTime) {
        this.stealTime = stealTime;
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "steal_user_id", "steal_name", "steal_alli_short_name", "steal_alli_name", "steal_server_id", "score", "fish_num", "steal_time"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { stealUserId, stealName, stealAlliShortName, stealAlliName, stealServerId, score, fishNum, stealTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public ViewCatchFishStealRecord toView() {
        ViewCatchFishStealRecord view = new ViewCatchFishStealRecord();
        view.serverId = this.stealServerId;
        view.alliShortName = this.stealAlliShortName;
        view.allianceName = this.stealAlliName;
        view.name = this.stealName;
        view.score = this.score;
        view.fishNum = this.fishNum;
        view.time = this.stealTime;
        return view;
    }
}
