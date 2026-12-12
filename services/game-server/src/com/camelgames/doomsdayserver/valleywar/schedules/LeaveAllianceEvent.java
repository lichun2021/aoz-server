package com.camelgames.doomsdayserver.valleywar.schedules;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarNodeRetreat;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarRouter;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;

public class LeaveAllianceEvent extends ScheduleEvent {

    long allianceId;
    long userId;

    public LeaveAllianceEvent(long allianceId, long userId) {
        super(0);
        this.allianceId = allianceId;
        this.userId = userId;
    }

    @Override
    public void exec() {
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ValleyFormation fa = ValleyWarDbToolManager.instance.findFormationByUserId(allianceId, act.getActId(), userId);
        if (fa == null) {
            return;
        }
        RPCValleyWarNodeRetreat.Request request = new RPCValleyWarNodeRetreat.Request();
        request.actId = act.getActId();
        request.nodeId = fa.getNodeId();
        request.chief = false;
        request.alliId = allianceId;
        request.userId = userId;
        ValleyWarRouter.routeToMinSvr(userId, request, null);
        LoggerService.debug("leaveAlliance userId:" + userId + " alliId: " + allianceId);

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }


}
