package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.utils.RewardUtil;

public class Welfare {
    private int id;
    private String name;
    private List<Long> userIds;
    private List<Reward> rewards;

    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.name = rs.getString("name");
        String userIdsStr = rs.getString("user_ids");
        userIds = GameUtility.convertStringToList(userIdsStr == null ? "" : userIdsStr.trim(), Long.class);
        String rewardsStr = rs.getString("rewards");
        List<Integer> rewardIntList = GameUtility.convertStringToList(rewardsStr == null ? "" : rewardsStr.trim(), Integer.class);
        List<Reward> trs = RewardUtil.fromList(rewardIntList);
        rewards = new ArrayList<Reward>();
        for (Reward reward : trs) {
            rewards.add(new Reward(reward.getId(), ConfUtil.getDataLevel(reward.getLevel()), reward.getCount()));
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }

}
