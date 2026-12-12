package com.camelgames.doomsdayserver.schedule;

import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.service.InCityWarActivityService;

public class FinishInCitywarActivityFinalRankEvent extends ScheduleEvent {
    long activityId;
    Map<Long, int[]> userRankMap;

    public FinishInCitywarActivityFinalRankEvent(long activityId, Map<Long, int[]> userRankMap) {
        super(0);
        this.activityId = activityId;
        this.userRankMap = userRankMap;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
        if (userRankMap.size() > 0) {
            Entry<Long, int[]> entry = userRankMap.entrySet().iterator().next();
            long userId = entry.getKey();
            int[] rankAndScore = entry.getValue();
            int rank = rankAndScore[0];
            int score = rankAndScore[1];
            InCityWarActivityService.instance.giveFinalReward(activityId, userId, rank, score);
            userRankMap.remove(userId);
            if (userRankMap.size() > 0) {
                ScheduleEventManager.instance.submit(new FinishInCitywarActivityFinalRankEvent(this.activityId, userRankMap));
            }
        }
    }

}
