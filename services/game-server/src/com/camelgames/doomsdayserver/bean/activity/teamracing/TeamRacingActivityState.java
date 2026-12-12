package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

/**
 * @Title: TeamRacingActivityState
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState.java
 * @Description: 独对竞赛活动状态
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-10
 */
@CacheAnnotation(prefix = "team_racing_state")
public class TeamRacingActivityState extends EntryObject implements SqlObject {
    public static final transient String EntryTableName = "team_racing_activity_state";
    private static final long serialVersionUID = 2453027770335543075L;

    private long activityId;
    private int startTimeSecond;
    private int groupId;
    private int isSendReward;
    private int isSendLvlReward;
    private int isSendRewardAllSuccess;//此字段仅代表已经执行了发奖操作,可能还没有在事件中具体执行发奖操作,重新发奖更改本状态和对应的isSendReward/isSendLvlReward/isSendUserScoreRankRwds
    private int isClearApplyRequest;
    private int isSendUserScoreRankRwds;

    private int endMatchTimeSecond;
    private int endFightTimeSecond;
    private int endShowTimeSecond;
    private int updateTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.startTimeSecond = rs.getInt("start_time");
        this.groupId = rs.getInt("group_id");
        this.isSendReward = rs.getInt("is_send_reward");
        this.isSendLvlReward = rs.getInt("is_send_lvl_reward");
        this.isSendRewardAllSuccess = rs.getInt("is_send_reward_all_success");
        this.endMatchTimeSecond = rs.getInt("end_match_second");
        this.endFightTimeSecond = rs.getInt("end_fight_second");
        this.endShowTimeSecond = rs.getInt("end_show_second");
        this.isClearApplyRequest = rs.getInt("is_clear_apply_request");
        this.isSendUserScoreRankRwds = rs.getInt("is_send_user_score_rank_rwds");

        this.updateTime = rs.getInt("update_time");
    }

    public boolean isFight() {
        return this.endMatchTimeSecond <= Time.nowInt() && Time.nowInt() <= this.endFightTimeSecond;
    }

    public boolean isMatch() {
        return this.startTimeSecond <= Time.nowInt() && Time.nowInt() <= this.endMatchTimeSecond;
    }

    public boolean isSendRewardPeriod() {
        return this.endFightTimeSecond <= Time.nowInt();
    }

    public boolean isSendRankRewardFinish() {
        return this.isSendRewardAllSuccess == 1;
    }


    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"activity_id", "start_time", "end_match_second", "end_fight_second", "end_show_second", "group_id", "is_send_reward",
                "is_send_lvl_reward", "is_send_reward_all_success", "is_clear_apply_request", "is_send_user_score_rank_rwds", "update_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{activityId, startTimeSecond, endMatchTimeSecond, endFightTimeSecond, endShowTimeSecond, groupId, isSendReward, isSendLvlReward,
                isSendRewardAllSuccess, isClearApplyRequest, isSendUserScoreRankRwds, updateTime};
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
        return new String[]{"activity_id"};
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
        return new long[]{this.activityId};
    }


    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        activityId = id;
    }

    @Override
    public long getEntryObjectId() {
        return activityId;
    }

    public long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getStartTimeSecond() {
        return startTimeSecond;
    }

    public void setStartTimeSecond(int startTimeSecond) {
        this.startTimeSecond = startTimeSecond;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getIsSendReward() {
        return isSendReward;
    }

    public void setIsSendReward(int isSendReward) {
        this.isSendReward = isSendReward;
    }

    public int getEndMatchTimeSecond() {
        return endMatchTimeSecond;
    }

    public void setEndMatchTimeSecond(int endMatchTimeSecond) {
        this.endMatchTimeSecond = endMatchTimeSecond;
    }

    public int getEndFightTimeSecond() {
        return endFightTimeSecond;
    }

    public void setEndFightTimeSecond(int endFightTimeSecond) {
        this.endFightTimeSecond = endFightTimeSecond;
    }

    public int getEndShowTimeSecond() {
        return endShowTimeSecond;
    }

    public void setEndShowTimeSecond(int endShowTimeSecond) {
        this.endShowTimeSecond = endShowTimeSecond;
    }

    public int getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(int updateTime) {
        this.updateTime = updateTime;
    }

    public int getMatchTimeLeft() {
        return Math.max(0, this.endMatchTimeSecond - Time.nowInt());
    }

    public int getIsSendLvlReward() {
        return isSendLvlReward;
    }

    public void setIsSendLvlReward(int isSendLvlReward) {
        this.isSendLvlReward = isSendLvlReward;
    }

    public int getIsSendRewardAllSuccess() {
        return isSendRewardAllSuccess;
    }

    public void setIsSendRewardAllSuccess(int isSendRewardAllSuccess) {
        this.isSendRewardAllSuccess = isSendRewardAllSuccess;
    }

    public int getIsClearApplyRequest() {
        return isClearApplyRequest;
    }

    public void setIsClearApplyRequest(int isClearApplyRequest) {
        this.isClearApplyRequest = isClearApplyRequest;
    }

    public int getIsSendUserScoreRankRwds() {
        return isSendUserScoreRankRwds;
    }

    public void setIsSendUserScoreRankRwds(int isSendUserScoreRankRwds) {
        this.isSendUserScoreRankRwds = isSendUserScoreRankRwds;
    }
}
