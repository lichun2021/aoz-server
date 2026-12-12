package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSetDefFormation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

public class TKSetDefFormationCallbackEvent extends TKCallbackEvent {

    public static Class<RPCTKSetDefFormation.Response> clazz = RPCTKSetDefFormation.Response.class;
    
    private RPCTKSetDefFormation.Response response;
    
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKSetDefFormation.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKSetDefFormation-res:" + response);
        this.commitToSend(this.response);
        if (response.success) {
            RPCTKSetDefFormation.Response res = new RPCTKSetDefFormation.Response();
            res.fa = response.fa;
            Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.alliId);
            res.sid = 0;
            res.success = true;
            member.remove(response.userId);
            res.users = new ArrayList<Long>(member);
            this.commitToSend(res);
        }
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
