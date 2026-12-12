package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "UserSurveyQueAct_")
public class UserSurveyQueAct extends UserActivityBasic {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_survey_que_act";

    private int questId;
    private int rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.questId = rs.getInt("quest_id");
        this.rewardTime = rs.getInt("reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "quest_id", "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.questId, this.rewardTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getQuestId() {
        return questId;
    }

    public void setQuestId(int questId) {
        this.questId = questId;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean isReward() {
        return this.rewardTime > 0;
    }

}
