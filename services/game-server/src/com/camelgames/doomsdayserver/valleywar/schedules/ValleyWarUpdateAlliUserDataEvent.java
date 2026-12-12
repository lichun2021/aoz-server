package com.camelgames.doomsdayserver.valleywar.schedules;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarUpdateAlliUserData;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.valleywar.ValleyWarRouter;

public class ValleyWarUpdateAlliUserDataEvent extends ScheduleEvent {
    public RPCValleyWarUpdateAlliUserData.Request request;

    public long userId;

    public ValleyWarUpdateAlliUserDataEvent(long delay, long userId, RPCValleyWarUpdateAlliUserData.Request request) {
        super(delay);
        this.request = request;
        this.userId = userId;
    }

    @Override
    public void exec() {
        ValleyWarRouter.routeToMinSvr(userId, request, null);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }
}
