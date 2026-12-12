package com.camelgames.doomsdayserver.valleywar.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyUseItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

public class ValleyWarUseItemCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyUseItem.Response> clazz = RPCValleyUseItem.Response.class;

    private RPCValleyUseItem.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyUseItem.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyUseItem-res:" + response);

        this.commitToSend(this.response);

        if (response.success) {
        	RewardService.getInstance().pay(AccountService.instance.getUserInfo(response.userId), response.innerReq.itemId, 1);
            RPCValleyUseItem.Response res = new RPCValleyUseItem.Response();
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
        return this.getClass().getSimpleName();
    }

}
