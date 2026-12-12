package com.camelgames.doomsdayserver.threekingdom.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKUseItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.valleywar.callbacks.ValleyWarCallbackEvent;

public class TKWarUseItemCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCTKUseItem.Response> clazz = RPCTKUseItem.Response.class;

    private RPCTKUseItem.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKUseItem.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKUseItem-res:" + response);

        this.commitToSend(this.response);

        if (response.success) {
        	RewardService.getInstance().pay(AccountService.instance.getUserInfo(response.userId), response.innerReq.itemId, 1);
        	RPCTKUseItem.Response res = new RPCTKUseItem.Response();
            res.nodeInfo = response.nodeInfo;
            Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.alliId);
            res.sid = 0;
            res.success = true;
            res.nodeId = response.nodeId;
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
