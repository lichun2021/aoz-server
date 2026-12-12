package com.camelgames.doomsdayserver.buildActivity.schedules;

import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingRouter;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityUpdateUserInfo;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class BuildActUpdateCrossUserInfoEvent extends ScheduleEvent {

    public RPCBuildActivityUpdateUserInfo.Request request;
    public long userId;

    public BuildActUpdateCrossUserInfoEvent(long delay, long userId, RPCBuildActivityUpdateUserInfo.Request request) {
        super(delay);
        this.request = request;
        this.userId = userId;
    }

    @Override
    public void exec() {
        GroupPurchasingRouter.routeToMinSvr(userId, request, null);
    }

    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }
}
