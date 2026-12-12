package com.camelgames.crosskingdomwarserver.rpc.impl;

import com.camelgames.crosskingdomwarserver.giveflower.GiveFlowerActivityService;
import com.camelgames.crosskingdomwarserver.rpc.RPCAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerUpdateCrossUser;

@RPCAnnotation
public class GiveFlowerActivityCrossHandler {

    @RPCMethodAnnotation(auth = false)
    public void fifthAnniversaryGiveFlowerUpdateUserInfo(RequestContext context, RPCFifthAnniversaryGiveFlowerUpdateCrossUser.Request request) {
        GiveFlowerActivityService.instance.updateCrossUser(request.updateUser);
    }
}
