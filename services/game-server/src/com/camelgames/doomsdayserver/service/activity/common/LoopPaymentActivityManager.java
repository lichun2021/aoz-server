package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;

public class LoopPaymentActivityManager extends LoopMojoActivityManager {

    public static LoopPaymentActivityManager instance;

    public LoopPaymentActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.LoopPayment;
    }


}
