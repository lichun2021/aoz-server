package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;

public class OpenPowerImproveRank {
    public long userId;
    public int rank;
    public long score;
    public List<Reward> rewards;
    
    public OpenPowerImproveRank(long userId, int rank, long score, List<Reward> rewards) {
        this.userId = userId;
        this.rank = rank;
        this.score = score;
        this.rewards = rewards;
    }
}
