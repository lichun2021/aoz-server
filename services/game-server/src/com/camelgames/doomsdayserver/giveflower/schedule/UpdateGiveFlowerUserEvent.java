package com.camelgames.doomsdayserver.giveflower.schedule;

import com.camelgames.doomsdayserver.giveflower.GiveFlowerRouter;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerUpdateCrossUser;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class UpdateGiveFlowerUserEvent extends ScheduleEvent {

    public RPCFifthAnniversaryGiveFlowerUpdateCrossUser.Request request;
    public long userId;

    public UpdateGiveFlowerUserEvent(long delay, long userId, RPCFifthAnniversaryGiveFlowerUpdateCrossUser.Request request) {
        super(delay);
        this.request = request;
        this.userId = userId;
    }

    @Override
    public void exec() {
        GiveFlowerRouter.routeToMinSvr(userId, request, null);
    }

    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }
}
