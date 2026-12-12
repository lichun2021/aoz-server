package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class FinishNoviceProtectEvent extends ScheduleEvent {

    private long userId;

    public FinishNoviceProtectEvent(long userId, long delay) {
        super(delay);
        this.userId = userId;
    }

    @Override
    public void exec() {
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            AccountService.instance.removeNoviceProtect(userId, false);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId;
    }

}