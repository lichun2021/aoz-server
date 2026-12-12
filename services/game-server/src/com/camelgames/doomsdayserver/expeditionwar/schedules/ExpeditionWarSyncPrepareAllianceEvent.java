package com.camelgames.doomsdayserver.expeditionwar.schedules;

import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarRouter;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUsePrepareSkill;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ExpeditionWarSyncPrepareAllianceEvent extends ScheduleEvent {


    public RPCEWUsePrepareSkill.Request request;

    public long userId;

    public ExpeditionWarSyncPrepareAllianceEvent(long delay, long userId, RPCEWUsePrepareSkill.Request request) {
        super(delay);
        this.request = request;
        this.userId = userId;
    }

    @Override
    public void exec() {
        LoggerService.debug("execute sync prepare buff event.");
        ExpeditionWarRouter.routePrepareAllianceBuff(userId, request);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + request.allianceId + "_" + request.prepareLevel;
    }
}
