package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.cross.manager.ProtectManager;
import com.camelgames.doomsdayserver.service.LoggerService;

public class UnprotectAllibattleEvent extends ScheduleEvent {

    private long userId;
    private long warId;

    public UnprotectAllibattleEvent(long warId, long userId) {
        super();
        this.warId = warId;
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            ProtectManager.unprotect(warId, userId);
        } catch (Exception exp) {
            LoggerService.error(this.getId() + "  , " + exp.getMessage());
        } finally {
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId;
    }

}
