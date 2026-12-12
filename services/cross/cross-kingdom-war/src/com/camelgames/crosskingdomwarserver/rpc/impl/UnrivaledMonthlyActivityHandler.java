package com.camelgames.crosskingdomwarserver.rpc.impl;

import com.camelgames.crosskingdomwarserver.rpc.RPCAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.unrivaledMonthly.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCUpdateUnrivaledMonthlyCrossData;

@RPCAnnotation
public class UnrivaledMonthlyActivityHandler {

    @RPCMethodAnnotation(auth = false)
    public void updateUnrivaledMonthlyData(RequestContext context,  RPCUpdateUnrivaledMonthlyCrossData.Request request) {
        UnrivaledMonthlyActivityService.instance.updateUserCrossData(request.view, request.activityId, request.groupId);
    }
}
