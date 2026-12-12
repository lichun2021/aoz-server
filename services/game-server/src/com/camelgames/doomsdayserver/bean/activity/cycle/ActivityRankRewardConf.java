package com.camelgames.doomsdayserver.bean.activity.cycle;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;

public class ActivityRankRewardConf {
    int startIndex;
    int endIndex;
    List<Reward> rewards;
    
    public ActivityRankRewardConf(int startInd,int endInd,List<Reward> rewards){
        this.startIndex = startInd;
        this.endIndex = endInd;
        this.rewards = rewards;
    }
    
    
    public final ActivityRankReward toMessage() {
        ActivityRankReward message = new ActivityRankReward();
        message.startIndex = startIndex;
        message.endIndex = endIndex;
        message.rewards = rewards;      
        return message;
    }
    public boolean isCurrentReward(int rank){
        if(rank>=startIndex && rank<=endIndex){
            return true;
        }
        return false;
    }

    public List<Reward> getRewards() {
        return rewards;
    }
    
}
