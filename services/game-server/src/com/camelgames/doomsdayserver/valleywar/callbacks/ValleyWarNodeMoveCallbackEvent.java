package com.camelgames.doomsdayserver.valleywar.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarNodeMove;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

public class ValleyWarNodeMoveCallbackEvent extends ValleyWarCallbackEvent {
    public static Class<RPCValleyWarNodeMove.Response> clazz = RPCValleyWarNodeMove.Response.class;

    private RPCValleyWarNodeMove.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarNodeMove.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarNodeMove-res:" + response);

        this.commitToSend(this.response);
        if (response.success) {
            RPCValleyWarNodeMove.Response res = new RPCValleyWarNodeMove.Response();
            res.nodeInfo = response.nodeInfo;
            Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.alliId);
            member.remove(response.userId);
            res.sid = 0;
            res.success = true;
            res.users = new ArrayList<Long>(member);
            this.commitToSend(res);
        }

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
