package com.camelgames.doomsdayserver.grouppurchasing.schedules;

import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingRouter;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingUpdateAlliUserData;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class GroupPurchasingUpdateUserScoreEvent extends ScheduleEvent {

    public RPCGroupPurchasingUpdateAlliUserData.Request request;
    
    public long userId;
    
    public GroupPurchasingUpdateUserScoreEvent(long delay, long userId, RPCGroupPurchasingUpdateAlliUserData.Request request) {
        super(delay);
        this.request = request;
        this.userId = userId;
    }
    
    @Override
    public void exec() {
        LoggerService.debug("GroupPurchasingUpdateUserScoreEvent {} {}", request.viewUser, request.viewAlli);
        GroupPurchasingRouter.routeToMinSvr(userId, request, null);
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }
}
