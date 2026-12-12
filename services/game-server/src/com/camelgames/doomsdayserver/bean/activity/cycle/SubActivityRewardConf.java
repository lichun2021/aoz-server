package com.camelgames.doomsdayserver.bean.activity.cycle;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityTask;

public class SubActivityRewardConf {
    private int target;
    private List<Reward> reward;

    public SubActivityRewardConf(int target, List<Reward> reward) {
        this.target = target;
        this.reward = reward;
    }
    public ActivityTask toMessage(){
        ActivityTask task  = new ActivityTask();
        task.target = target;
        List<Reward> mrewards = new ArrayList<Reward>();
        for(Reward r:reward){
            Reward nr = new Reward(r.getId(), r.getLevel(), r.getCount());
            mrewards.add(nr);
        }       
        task.rewards = mrewards;
        return task;
    }
    public int getTarget() {
        return target;
    }
    public void setTarget(int target) {
        this.target = target;
    }
    public List<Reward> getReward() {
        return reward;
    }
    public void setReward(List<Reward> reward) {
        this.reward = reward;
    }
    
}
