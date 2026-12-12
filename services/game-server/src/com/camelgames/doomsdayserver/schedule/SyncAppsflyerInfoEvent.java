package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class SyncAppsflyerInfoEvent extends ScheduleEvent {
    private long userId;
    public SyncAppsflyerInfoEvent(long userId, long delay) {
        super(delay);
        this.userId = userId;
    }

    @Override
    public void exec() {
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            AccountExtService.instance.syncAppsflyerInfo(userId);
        } else {
            LoggerService.debug("SyncAppsflyerInfoEvent find other server user {}", userId);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
