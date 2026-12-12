package com.camelgames.doomsdayserver.valleywar.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSetFormation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

public class ValleyWarSetFormationCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarSetFormation.Response> clazz = RPCValleyWarSetFormation.Response.class;

    private RPCValleyWarSetFormation.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarSetFormation.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarSetFormation-res:" + response);

        this.commitToSend(this.response);
        if (response.success) {

            RPCValleyWarSetFormation.Response res = new RPCValleyWarSetFormation.Response();
            res.nodeInfo = response.nodeInfo;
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
