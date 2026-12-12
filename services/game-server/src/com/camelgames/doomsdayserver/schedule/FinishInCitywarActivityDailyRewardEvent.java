package com.camelgames.doomsdayserver.schedule;

import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.service.InCityWarActivityService;

public class FinishInCitywarActivityDailyRewardEvent extends ScheduleEvent {
    long activityId;
    Map<Long, Integer> userScoreMap;
    long rewardTime;

    @Deprecated
    public FinishInCitywarActivityDailyRewardEvent(long activityId, Map<Long, Integer> userScoreMap, long rewardTime) {
        super(0);
        this.activityId = activityId;
        this.userScoreMap = userScoreMap;
        this.rewardTime = rewardTime;
    }

    @Override
    public String getId() {
        return String.format("%s_%d_%d", this.getClass().getName(), activityId, rewardTime);
    }

    @Override
    public void exec() {
        if (userScoreMap.size() > 0) {
            Entry<Long, Integer> entry = userScoreMap.entrySet().iterator().next();
            long userId = entry.getKey();
            int score = entry.getValue();
            InCityWarActivityService.instance.giveDailyReward(activityId, rewardTime, userId, score);
            userScoreMap.remove(userId);
            if (userScoreMap.size() > 0) {
                ScheduleEventManager.instance.submit(new FinishInCitywarActivityDailyRewardEvent(this.activityId, userScoreMap, rewardTime));
            }
        }
    }

}
