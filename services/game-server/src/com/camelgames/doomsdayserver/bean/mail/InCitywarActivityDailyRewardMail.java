package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailInCitywarDailyReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "incitywar_daily_reward")
public class InCitywarActivityDailyRewardMail extends MailBasic {

    private static final long serialVersionUID = 4747090424430595720L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.InCitywarActivityDailyReward);
    }

    public static transient String EntryTableName = "mail_incity_war_activity_daily_reward";

    private long activityId;
    private int score;
    private long rewardTime;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.score = rs.getInt("score");
        this.activityId = rs.getLong("activity_id");
        this.rewardTime = rs.getLong("reward_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "score", "reward_time",
                "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                score, rewardTime, activityId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailInCitywarDailyReward view = new ViewMailInCitywarDailyReward();
        view.score = this.score;
        return view;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

}
