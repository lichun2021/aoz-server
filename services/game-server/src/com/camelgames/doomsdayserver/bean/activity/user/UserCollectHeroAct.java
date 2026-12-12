package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameEnums.CollectHeroTask;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

@CacheAnnotation(prefix = "u_c_hero_a")
public class UserCollectHeroAct extends UserActivityBasic {

    private static final long serialVersionUID = 1436164053811932150L;

    public static final String EntryTableName = "user_collect_hero_act";

    private int endTime;
    // 已完成的分组
    private Set<Integer> complete = Sets.newHashSet();
    private List<Integer> groupRewardList = Lists.newArrayList();
    private List<Integer> rewardList = Lists.newArrayList();
    private boolean mail;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        endTime = rs.getInt("end_time");
        complete = GameUtility.convertStringToSet(rs.getString("complete"), Integer.TYPE);
        groupRewardList = GameUtility.convertStringToList(rs.getString("group_reward"), Integer.TYPE);
        rewardList = GameUtility.convertStringToList(rs.getString("reward"), Integer.TYPE);
        mail = rs.getBoolean("mail");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "end_time", "complete", "group_reward", "reward", "mail" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] {
                endTime,
                GameUtility.convertListToString(complete),
                GameUtility.convertListToString(groupRewardList),
                GameUtility.convertListToString(rewardList),
                mail ? 1 : 0
        };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public boolean isEnd(long now) {
        return this.endTime * 1000L <= now;
    }

    public Set<Integer> getComplete() {
        return complete;
    }

    public boolean isComplete(int groupId) {
        return this.complete.contains(groupId);
    }

    public List<Integer> getGroupRewardList() {
        return groupRewardList;
    }

    // (0 or null:未领取 1:可领取 2:已领取)
    public boolean haveGroupReward(int groupId) {
        return groupRewardList.contains(groupId);
    }

    public void setGroupRewardList(List<Integer> groupRewardList) {
        this.groupRewardList = groupRewardList;
    }

    public List<Integer> getRewardList() {
        return rewardList;
    }

    public int bigRewardState(CollectHeroTask task) {
        return rewardList.contains(task.id()) ? RewardStatus.received.id() : RewardStatus.locked.id();
    }

    public void setRewardList(List<Integer> rewardList) {
        this.rewardList = rewardList;
    }

    public boolean isMail() {
        return mail;
    }

    public void setMail(boolean mail) {
        this.mail = mail;
    }
}
