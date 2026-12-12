package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ChangeAllianceRelationEvent extends ScheduleEvent {

    private long userId;

    public ChangeAllianceRelationEvent(long userId) {
        super(Time.Second);
        this.userId = userId;
    }

    @Override
    public void exec() {
        long viewportId = WorldUserManager.getInstance().getUserRead(userId).getViewportNodeId();
        if (viewportId == -1) {
            return;
        }
        CrossOptimizeManager.sendSyncMapDataViewPortMessage(Lists.newArrayList(userId), viewportId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

    public static void submitEvent(long userId) {
        ChangeAllianceRelationEvent evt = new ChangeAllianceRelationEvent(userId);
        if (ScheduleEventManager.instance.hasFuture(evt.getId())) {
            return;
        }
        ScheduleEventManager.instance.submit(evt);
    }

}
