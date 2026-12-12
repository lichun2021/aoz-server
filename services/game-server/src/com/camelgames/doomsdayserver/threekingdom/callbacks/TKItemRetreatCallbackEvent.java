package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKItemRetreat;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.valleywar.callbacks.ValleyWarCallbackEvent;

public class TKItemRetreatCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCTKItemRetreat.Response> clazz = RPCTKItemRetreat.Response.class;

    private RPCTKItemRetreat.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKItemRetreat.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKItemRetreat-res:" + response);

        this.commitToSend(this.response);

        if (response.success) {
        	
        	RPCTKItemRetreat.Response res = new RPCTKItemRetreat.Response();
            res.nodeInfo = response.nodeInfo;
            Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.alliId);
            res.sid = 0;
            res.success = true;
            res.innerReq = response.innerReq;
            member.remove(response.userId);
            res.users = new ArrayList<Long>(member);
            this.commitToSend(res);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
