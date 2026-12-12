package com.camelgames.doomsdayserver.valleywar.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyAllianceNodeMove;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

public class ValleyAllianceNodeMoveCallbackEvent extends ValleyWarCallbackEvent {
    public static Class<RPCValleyAllianceNodeMove.Response> clazz = RPCValleyAllianceNodeMove.Response.class;

    private RPCValleyAllianceNodeMove.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyAllianceNodeMove.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyAllianceNodeMove-res:" + response);

        this.commitToSend(this.response);
        if (response.success) {
        	RPCValleyAllianceNodeMove.Response res = new RPCValleyAllianceNodeMove.Response();
            res.nodeInfo = response.nodeInfo;
            Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.allianceId);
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
