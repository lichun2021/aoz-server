package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;

public class CheckCrossMineAttackEvent extends ScheduleEvent {
    
    long userId;
    String msgUUID;

    public CheckCrossMineAttackEvent(long userId, String msgUUID, long delay) {
        super(delay);
        this.msgUUID = msgUUID;
        this.userId = userId;
    }
    @Override
    public void exec() {
        CrossMineLocalService.instance.checkAttackUUID(userId, msgUUID);
    }

    @Override
    public String getId() {
        return this.getClass().getName() + "_" + userId;
    }
}
