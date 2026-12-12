package com.camelgames.doomsdayserver.valleywar.callbacks;

import java.util.ArrayList;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyItemRetreat;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

public class ValleyItemRetreatCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyItemRetreat.Response> clazz = RPCValleyItemRetreat.Response.class;

    private RPCValleyItemRetreat.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyItemRetreat.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyItemRetreat-res:" + response);

        this.commitToSend(this.response);

        if (response.success) {
//        	ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(response.userId, response.innerReq.itemId);
//        	Assertion.isTrue(item != null && item.getCount() > 0, RPCErrorType.ErrorValleyWarItemNotEnough, "user %d item %d not enough",response.userId, response.innerReq.itemId);
//        	UserInfo userInfo = AccountService.instance.getUserInfo(response.userId);
//        	if(userInfo != null && userInfo.isLocalUser()) {
//        		RewardService.getInstance().giveReward(userInfo, response.innerReq.itemId, 1);
//        	}
        	
        	RPCValleyItemRetreat.Response res = new RPCValleyItemRetreat.Response();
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
