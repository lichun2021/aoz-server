package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;

public class LoopConsumeActivityManager extends LoopMojoActivityManager {

    public static LoopConsumeActivityManager instance;

    public LoopConsumeActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.LoopConsume;
    }


}
