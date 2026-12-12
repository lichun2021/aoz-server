package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;

public class RecordUnrivaledScoreEvent extends ScheduleEvent {

    private long userId;
    private long activityId;
    private int userScore;
    private int maxScore;
    private int enhanceLevel;

    public RecordUnrivaledScoreEvent(long delay, long userId, long activityId, int userScore, int maxScore, int enhanceLevel) {
        super(delay);
        this.userId = userId;
        this.activityId = activityId;
        this.userScore = userScore;
        this.maxScore = maxScore;
        this.enhanceLevel = enhanceLevel;
    }

    @Override
    public void exec() {
        try {
            UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(activityId, userId, GameEnums.UnrivaledMonthlyLogType.RecordScoreError, userScore, maxScore, enhanceLevel, 0);
        } catch (Exception e) {
            LoggerService.error("add record_unrivaled_error log error");
        }
    }
}
