package com.camelgames.doomsdayserver.threekingdom.schedules;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKUpdateAlliUserData;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomRouter;

public class ThreeKingdomUpdateAlliUserDataEvent extends ScheduleEvent {
    public RPCTKUpdateAlliUserData.Request request;

    public long userId;

    public ThreeKingdomUpdateAlliUserDataEvent(long delay, long userId, RPCTKUpdateAlliUserData.Request request) {
        super(delay);
        this.request = request;
        this.userId = userId;
    }

    @Override
    public void exec() {
        ThreeKingdomRouter.routeToMinSvr(userId, request, null);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }
}
