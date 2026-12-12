package com.camelgames.doomsdayserver.valleywar.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarNodeRetreat;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarMailManager;

public class ValleyWarNodeRetreatCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarNodeRetreat.Response> clazz = RPCValleyWarNodeRetreat.Response.class;

    private RPCValleyWarNodeRetreat.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarNodeRetreat.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarNodeRetreat-res:" + response);

        if (response.success && !response.userId.toString().equals(response.nodeUserId.toString())) {
            ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(response.innerReq.actId);
            ValleyWarMailManager.repatriateMail(response.nodeUserId, conf,response.userId,response.innerReq.nodeId);
        }

        this.commitToSend(this.response);
        if (response.success) {
            RPCValleyWarNodeRetreat.Response res = new RPCValleyWarNodeRetreat.Response();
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
